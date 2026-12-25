package com.homemadefood.app.data.remote

object ApiConfig {
    val BASE_URL = com.homemadefood.app.BuildConfig.API_BASE_URL

    fun resolveMediaUrl(
        imageUrl: String?
    ): String? {
        val value =
            imageUrl
                ?.trim()
                .orEmpty()

        if (value.isBlank()) {
            return null
        }

        if (
            value.startsWith(
                "http://",
                ignoreCase = true
            ) ||
            value.startsWith(
                "https://",
                ignoreCase = true
            )
        ) {
            return value
        }

        return BASE_URL.trimEnd('/') +
                "/" +
                value.trimStart('/')
    }
}