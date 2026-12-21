package com.gouying.app.teststack

import app.cash.turbine.test
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

/** 验证测试依赖链路（MockWebServer + OkHttp + Turbine + coroutines-test）已接通（tasks 1.7）。 */
class TestStackSmokeTest {

    @Test
    fun mockWebServerServesAndTurbineCollectsFlow() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"ok":true}"""))
        server.start()
        try {
            val request = Request.Builder().url(server.url("/ping")).build()
            OkHttpClient().newCall(request).execute().use { response ->
                assertEquals(200, response.code)
                assertEquals("""{"ok":true}""", response.body?.string())
            }
            assertEquals("/ping", server.takeRequest().path)
        } finally {
            server.shutdown()
        }

        flowOf("first", "second").test {
            assertEquals("first", awaitItem())
            assertEquals("second", awaitItem())
            awaitComplete()
        }
    }
}
