package com.codeleet.toodoo.api

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Refuses every request while the app is used without an account (spec
 * 2026-12-26). Nothing asks for one then; this keeps the promise "no internet
 * connection" also when a later change has a mistake.
 */
class NetworkGuard(private val isLocal: () -> Boolean) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (isLocal()) throw IOException("No requests without an account.")
        return chain.proceed(chain.request())
    }
}
