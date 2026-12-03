package app.twicast.tv.feature.home

import app.twicast.tv.core.network.Clock
import app.twicast.tv.data.model.AppResult
import app.twicast.tv.data.model.AuthState
import app.twicast.tv.data.model.Stream
import app.twicast.tv.data.model.User
import app.twicast.tv.data.repository.AuthRepository
import app.twicast.tv.data.repository.StreamsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Home's rows as Twitch answered them, before they become a screen. */
sealed interface HomeFeed {
    data class Guest(val regional: AppResult<List<Stream>>, val worldwide: AppResult<List<Stream>>) : HomeFeed

    /** [recommended] and [regional] are null when [followed] failed: they are asked from its answer. */
    data class SignedIn(
        val user: User,
        val followed: AppResult<List<Stream>>,
        val language: String,
        val recommended: AppResult<List<Stream>>?,
        val regional: AppResult<List<Stream>>?,
    ) : HomeFeed

    /** Every request answered: nothing for home to retry. */
    val complete: Boolean
        get() = when (this) {
            is Guest -> regional is AppResult.Success && worldwide is AppResult.Success
            is SignedIn -> followed is AppResult.Success && recommended is AppResult.Success && regional is AppResult.Success
        }
}

/** Home's requests, the same for the startup prefetch and for home itself. */
internal suspend fun fetchHomeFeed(user: User?, streams: StreamsRepository, deviceLanguage: String): HomeFeed = coroutineScope {
    if (user == null) {
        val regional = async { streams.getTopStreams(deviceLanguage, RowSize) }
        val worldwide = async { streams.getTopStreams(null, RowSize) }
        return@coroutineScope HomeFeed.Guest(regional.await(), worldwide.await())
    }
    val followed = streams.getFollowedStreams(user.id, FollowedLimit)
    val live = (followed as? AppResult.Success)?.value
        ?: return@coroutineScope HomeFeed.SignedIn(user, followed, deviceLanguage, null, null)
    val language = viewerLanguage(live, deviceLanguage)
    val regional = async { streams.getTopStreams(language, RowSize) }
    val recommended = async { streams.getTopStreamsInCategories(topCategories(live), language, RowSize + live.size) }
    HomeFeed.SignedIn(user, followed, language, recommended.await(), regional.await())
}

/**
 * Loads home's rows as the app starts, while the screen is still being built: on a 2 GB TV home asked for them
 * only ~0.8 s in, then drew a skeleton first. Not extra requests, the same ones earlier: home takes the answer
 * ([takeReady]) and draws the rows at once; when it comes first, its identical requests wait in the repositories'
 * caches for these.
 */
@Singleton
class HomePrefetch @Inject constructor(
    private val authRepository: AuthRepository,
    private val streamsRepository: StreamsRepository,
    private val clock: Clock,
    locale: Locale,
) {
    private val deviceLanguage = locale.language
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var ready: Pair<HomeFeed, Long>? = null

    fun start() {
        scope.launch { prefetch() }
    }

    internal suspend fun prefetch() {
        val user = (authRepository.authState.first { it != AuthState.Loading } as? AuthState.SignedIn)?.user
        val feed = fetchHomeFeed(user, streamsRepository, deviceLanguage)
        if (feed.complete) ready = feed to clock.nowMillis()
    }

    /** The prefetched rows, once, if they are fresh; null: home loads them itself. */
    fun takeReady(): HomeFeed? {
        val (feed, atMillis) = ready ?: return null
        ready = null
        return feed.takeIf { clock.nowMillis() - atMillis < HomeStaleMillis }
    }
}
