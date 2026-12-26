package com.codeleet.toodoo

import com.codeleet.toodoo.api.ApiClient
import com.codeleet.toodoo.api.NetworkGuard
import com.codeleet.toodoo.api.OfflineException
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

/** Without an account the app sends no request, whatever code asks for one (issue #21). */
class NetworkGuardTest {
    private val server = MockWebServer()
    private var local = true
    private val http = OkHttpClient.Builder().addInterceptor(NetworkGuard { local }).build()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.shutdown()

    private fun client() = ApiClient(http, server.url("/").toString().replace("localhost", "127.0.0.1"), "tok")

    @Test
    fun localModeSendsNothing() = runTest {
        val calls = listOf<suspend () -> Unit>(
            { client().login("ann", "secret") },
            { client().items() },
            { client().addItem("a") },
            { client().logout() },
        )
        for (call in calls) {
            try {
                call()
                fail("the request was sent")
            } catch (e: OfflineException) {
                // refused on the phone
            }
        }
        assertEquals(0, server.requestCount)
    }

    @Test
    fun accountModeSends() = runTest {
        local = false
        server.enqueue(MockResponse().setBody("""{"items":[],"open":0,"done":0,"hide_done":false,"label":null}"""))
        client().items()
        assertEquals(1, server.requestCount)
    }
}
