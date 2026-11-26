package com.smock210.mypet.auth.network

import android.util.Log
import com.smock210.mypet.BuildConfig
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Debug-only обход TLS для самоподписанного сертификата Auth API.
 *
 * Файл существует только в debug-варианте: в release-сборку этот код
 * (trust-all TrustManager) не попадает вообще, а не просто отключается
 * флагом. Включается `AUTH_INSECURE_DEBUG_TLS=true` в local.properties.
 *
 * Удалить после выпуска валидного сертификата на сервере.
 */
internal fun configureDebugTls(builder: OkHttpClient.Builder) {
    if (!BuildConfig.DEBUG || !BuildConfig.AUTH_INSECURE_DEBUG_TLS) return

    val trustAll = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    }
    val sslContext = SSLContext.getInstance("TLS").apply {
        init(null, arrayOf<TrustManager>(trustAll), SecureRandom())
    }
    builder.sslSocketFactory(sslContext.socketFactory, trustAll)
    builder.hostnameVerifier(HostnameVerifier { _, _ -> true })
    Log.w("AuthApi", "AUTH_INSECURE_DEBUG_TLS=true: проверка TLS отключена (только debug!)")
}
