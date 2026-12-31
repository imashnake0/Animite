package com.imashnake.animite.media.ext

import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.ApolloOfflineException
import com.apollographql.apollo.exception.CacheMissException
import com.imashnake.animite.media.R

val Throwable.title get() = when(this) {
    is ApolloNetworkException,
    is ApolloOfflineException,
    is CacheMissException -> R.string.connection_error

    is ApolloHttpException -> when(this.statusCode) {
        404 -> R.string.not_found
        429 -> R.string.too_many_requests
        in 500..599 -> R.string.server_error
        else -> R.string.generic_error
    }

    else -> R.string.generic_error
}

val Throwable.statusCode get() = when(this) {
    is ApolloHttpException -> this.statusCode
    else -> null
}

fun Throwable?.orDefault() = this ?: Throwable("null")
