package com.smock210.mypet.auth.network

import okhttp3.OkHttpClient

/**
 * В release-сборке обхода TLS нет: используется только системное хранилище
 * сертификатов. Функция оставлена как no-op, чтобы общий код ApiClient
 * собирался в обоих вариантах.
 */
internal fun configureDebugTls(builder: OkHttpClient.Builder) {
    // no-op
}
