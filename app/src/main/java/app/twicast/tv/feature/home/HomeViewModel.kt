package app.twicast.tv.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.twicast.tv.core.network.Clock
import app.twicast.tv.data.model.AppResult
import app.twicast.tv.data.model.AuthState
import app.twicast.tv.data.model.Stream
import app.twicast.tv.data.repository.AuthRepository
import app.twicast.tv.data.repository.HistoryEntry
import app.twicast.tv.data.repository.SignInPrompt
import app.twicast.tv.data.repository.StreamsRepository
import app.twicast.tv.data.repository.WatchHistoryRepository
import app.twicast.tv.data.repository.WatchHistoryRules
import app.twicast.tv.data.repository.WatchProgress
import app.twicast.tv.data.repository.WatchProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

internal const val FollowedLimit = 100
internal const val RowSize = 20
/** Recommendations come from the categories of the most-watched followed streams. */
internal const val RecommendationCategories = 5
/** Twitch's value for streams without a declared language. */
internal const val UnknownLanguage = "other"

/** Coming back to home after this long reloads it (the streams cache keeps answers for a minute anyway). */
const val HomeStaleMillis = 60_000L

/** While home stays on screen it refreshes at this pace: viewer counts and live channels change. */
const val HomeAutoRefreshMillis = 3 * 60_000L

/**
 * Signed-in home: live followed channels, recommendations, popular in the viewer's language.
 * Twitch exposes neither the viewer's region nor recommendations, so (MVP):
 *  - the viewer's language is the most common one among live followed channels, else the device language;
 *  - recommendations are the top streams in that language in the followed streams' categories (ТЗ 2.5).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val streamsRepository: StreamsRepository,
    private val history: WatchHistoryRepository,
    private val watchProgress: WatchProgressRepository,
    locale: Locale,
    private val clock: Clock,
    private val prefetch: HomePrefetch,
    private val signInPrompt: SignInPrompt = SignInPrompt(),
) : ViewModel() {

    private val deviceLanguage = locale.language
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var autoRefreshJob: Job? = null
    private var loadedAtMillis: Long? = null

    /** "Недавно смотрели" as last built; a reload of the other rows keeps it. */
    private var recent: List<RecentItem> = emptyList()
    private var historyEntries: List<HistoryEntry> = emptyList()
    private var positions: Map<String, WatchProgress> = emptyMap()
    private var recentJob: Job? = null

    init {
        // Usually the startup prefetch has the rows already: they are the first thing home draws, with no skeleton.
        val prefetched = prefetch.takeReady()
        if (prefetched != null) show(prefetched, keepOnFailure = false) else load(quietly = false)
        // Back from the player: the row changes at once, without waiting for the next refresh.
        viewModelScope.launch {
            combine(history.entries, watchProgress.progress, ::Pair).collect { (entries, progress) ->
                historyEntries = entries
                positions = progress
                refreshRecent()
            }
        }
    }

    /** Rebuilds "Недавно смотрели": which watched channels broadcast now comes from one request. */
    private fun refreshRecent() {
        recentJob?.cancel()
        recentJob = viewModelScope.launch {
            val entries = historyEntries.take(WatchHistoryRules.RowSize)
            val logins = entries.filterNot { it.isRecording }.map { it.channelLogin }
            // Unknown (no network): channels show as off air rather than hiding the row.
            val live = (streamsRepository.getLiveStreams(logins) as? AppResult.Success)?.value.orEmpty()
                .associateBy { it.userLogin.lowercase() }
            recent = recentItems(entries, positions, live)
            _uiState.update { state -> if (state is HomeUiState.Content) state.copy(recent = recent.toImmutableList()) else state }
        }
    }

    fun onRetry() = load(quietly = false)

    /**
     * Home is on screen (opened, or come back to from a stream or another section): reload if the rows are stale,
     * then keep refreshing while it stays visible.
     */
    fun onVisible() {
        val loadedAt = loadedAtMillis
        if (loadedAt != null && clock.nowMillis() - loadedAt >= HomeStaleMillis) load(quietly = true)
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (true) {
                delay(HomeAutoRefreshMillis)
                load(quietly = true)
            }
        }
    }

    fun onHidden() {
        autoRefreshJob?.cancel()
    }

    /**
     * [quietly]: a refresh of rows already on screen — no skeleton, and a failure keeps the old rows
     * (the next refresh tries again) instead of replacing them with an error.
     */
    private fun load(quietly: Boolean) {
        if (quietly && loadJob?.isActive == true) return
        loadJob?.cancel()
        val hasContent = _uiState.value is HomeUiState.Content
        if (!quietly || !hasContent) _uiState.value = HomeUiState.Loading
        loadJob = viewModelScope.launch {
            val user = (authRepository.authState.first { it != AuthState.Loading } as? AuthState.SignedIn)?.user
            show(fetchHomeFeed(user, streamsRepository, deviceLanguage), quietly && hasContent)
        }
    }

    /** «Позже» on the guest banner: gone until the app starts again. */
    fun onDismissSignInBanner() {
        signInPrompt.dismissed = true
        _uiState.update { if (it is HomeUiState.Content) it.copy(signInBanner = false) else it }
    }

    /** [keepOnFailure]: a refresh of rows on screen, which a failure leaves as they are. */
    private fun show(feed: HomeFeed, keepOnFailure: Boolean) {
        val state = when (feed) {
            is HomeFeed.Guest -> guestContent(feed)
            is HomeFeed.SignedIn -> signedInContent(feed)
        }
        if (state is HomeUiState.Error && keepOnFailure) return
        val now = clock.nowMillis()
        if (state !is HomeUiState.Error) loadedAtMillis = now
        _uiState.value = if (state is HomeUiState.Content) state.copy(updatedAtMillis = now) else state
        refreshRecent()
    }

    /** A guest's home: popular in the device language, then in the whole world (no followed channels to start from). */
    private fun guestContent(feed: HomeFeed.Guest): HomeUiState {
        val regionalStreams = when (val regional = feed.regional) {
            is AppResult.Failure -> return HomeUiState.Error(regional.error)
            is AppResult.Success -> regional.value
        }
        val regionalIds = regionalStreams.mapTo(HashSet()) { it.id }
        return HomeUiState.Content(
            userName = "",
            languageCode = deviceLanguage,
            followedLive = persistentListOf(),
            recommended = persistentListOf(),
            regional = regionalStreams.toImmutableList(),
            recent = recent.toImmutableList(),
            guest = true,
            signInBanner = !signInPrompt.dismissed,
            // A world list that failed only costs that row.
            worldwide = (feed.worldwide as? AppResult.Success)?.value.orEmpty().filterNot { it.id in regionalIds }.toImmutableList(),
        )
    }

    private fun signedInContent(feed: HomeFeed.SignedIn): HomeUiState {
        val followed = when (val result = feed.followed) {
            is AppResult.Failure -> return HomeUiState.Error(result.error)
            is AppResult.Success -> result.value
        }
        val recommended = feed.recommended
        val regional = feed.regional
        return when {
            recommended is AppResult.Failure -> HomeUiState.Error(recommended.error)
            regional is AppResult.Failure -> HomeUiState.Error(regional.error)
            else -> buildContent(
                userName = feed.user.displayName,
                language = feed.language,
                followed = followed,
                recommended = (recommended as AppResult.Success).value,
                regional = (regional as AppResult.Success).value,
            )
        }
    }

    private fun buildContent(
        userName: String,
        language: String,
        followed: List<Stream>,
        recommended: List<Stream>,
        regional: List<Stream>,
    ): HomeUiState {
        val followedIds = followed.mapTo(HashSet()) { it.userId }
        // Recommend only channels the user does not follow yet.
        val newChannels = recommended.filterNot { it.userId in followedIds }.take(RowSize)
        if (followed.isEmpty() && newChannels.isEmpty() && regional.isEmpty()) return HomeUiState.Empty(userName)
        return HomeUiState.Content(
            recent = recent.toImmutableList(),
            userName = userName,
            languageCode = language,
            followedLive = followed.toImmutableList(),
            recommended = newChannels.toImmutableList(),
            // Rows do not repeat each other: followed channels are already in the first row.
            regional = regional.filterNot { it.userId in followedIds }.toImmutableList(),
        )
    }
}

/** The viewer's language: the most common one among live followed channels, else the device's. */
internal fun viewerLanguage(followed: List<Stream>, deviceLanguage: String): String =
    followed.map { it.language }
        .filter { it.isNotEmpty() && it != UnknownLanguage }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
        ?: deviceLanguage

/** Categories to recommend from: those of the most watched followed streams. */
internal fun topCategories(followed: List<Stream>): List<String> =
    followed.sortedByDescending { it.viewerCount }
        .map { it.categoryId }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(RecommendationCategories)

/** The "Недавно смотрели" cards: recordings with their strip and time left, channels live or off air. */
internal fun recentItems(
    entries: List<HistoryEntry>,
    positions: Map<String, WatchProgress>,
    liveByLogin: Map<String, Stream>,
): List<RecentItem> = entries.map { entry ->
    val videoId = entry.videoId
    if (videoId != null) {
        val progress = positions[videoId]
        RecentItem.Recording(
            entry = entry,
            watchedFraction = progress?.watchedFraction,
            remainingMs = progress?.takeUnless { it.isFinished }?.let { it.durationMs - it.positionMs },
        )
    } else {
        RecentItem.Channel(entry, liveByLogin[entry.channelLogin.lowercase()])
    }
}
