package app.twicast.tv.data.repository

import app.twicast.tv.core.network.Clock
import app.twicast.tv.data.model.AppError
import app.twicast.tv.data.model.AppResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TtlCacheTest {
    private var now = 0L
    private val cache = TtlCache<String, Int>(Clock { now }, ttlMillis = 1_000)

    @Test
    fun `callers asking while a load runs share it instead of sending it again`() = runTest {
        var loads = 0
        val answer = CompletableDeferred<AppResult<Int>>()
        val load: suspend () -> AppResult<Int> = { loads++; answer.await() }
        val first = async { cache.getOrLoad("k", load) }
        val second = async { cache.getOrLoad("k", load) }
        runCurrent()
        answer.complete(AppResult.Success(7))

        assertEquals(AppResult.Success(7), first.await())
        assertEquals(AppResult.Success(7), second.await())
        assertEquals(1, loads)
    }

    @Test
    fun `a waiting caller loads itself when the first one is cancelled`() = runTest {
        val never = CompletableDeferred<AppResult<Int>>()
        val first = launch { cache.getOrLoad("k") { never.await() } }
        runCurrent()
        val second = async { cache.getOrLoad("k") { AppResult.Success(5) } }
        runCurrent()
        first.cancel()

        assertEquals(AppResult.Success(5), second.await())
    }

    @Test
    fun `answers are kept for the ttl, failures are not`() = runTest {
        var loads = 0
        cache.getOrLoad("k") { loads++; AppResult.Failure(AppError.Network) }
        cache.getOrLoad("k") { loads++; AppResult.Success(1) }
        cache.getOrLoad("k") { loads++; AppResult.Success(2) }
        assertEquals(2, loads)
        now = 1_000
        assertEquals(AppResult.Success(3), cache.getOrLoad("k") { AppResult.Success(3) })
    }
}
