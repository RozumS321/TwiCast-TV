package app.twicast.tv.data.repository

import app.twicast.tv.core.network.Clock
import app.twicast.tv.data.model.AppResult
import kotlinx.coroutines.CompletableDeferred

/**
 * In-memory cache of successful results for [ttlMillis] — saves the Helix rate limit (~800 points/min)
 * when the user returns to a screen. Failures are never cached.
 *
 * Callers asking for a key that is already loading wait for that load instead of sending the same request again:
 * the startup prefetch and home, or home and the sidebar's live count, share one answer.
 */
class TtlCache<K : Any, V>(
    private val clock: Clock,
    private val ttlMillis: Long,
) {
    private val lock = Any()
    private val entries = mutableMapOf<K, Entry<V>>()

    /** The load running for each key; completed with null when its caller was cancelled before an answer. */
    private val loading = mutableMapOf<K, CompletableDeferred<AppResult<V>?>>()

    suspend fun getOrLoad(key: K, load: suspend () -> AppResult<V>): AppResult<V> {
        while (true) {
            var mine = false
            val pending = synchronized(lock) {
                entries[key]?.takeIf { it.expiresAtMillis > clock.nowMillis() }?.let { return AppResult.Success(it.value) }
                loading.getOrPut(key) { mine = true; CompletableDeferred() }
            }
            if (!mine) {
                // The loading caller went away without an answer: load it here.
                pending.await()?.let { return it }
                continue
            }
            var result: AppResult<V>? = null
            try {
                result = load()
                return result
            } finally {
                synchronized(lock) {
                    loading.remove(key)
                    if (result is AppResult.Success) entries[key] = Entry(result.value, clock.nowMillis() + ttlMillis)
                }
                pending.complete(result)
            }
        }
    }

    private class Entry<V>(val value: V, val expiresAtMillis: Long)
}
