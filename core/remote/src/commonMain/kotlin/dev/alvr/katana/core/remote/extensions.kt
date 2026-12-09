package dev.alvr.katana.core.remote

import arrow.core.Either
import arrow.core.Option
import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.apollo.exception.DefaultApolloException
import com.apollographql.apollo.exception.HttpCacheMissException
import com.apollographql.apollo.exception.JsonDataException
import com.apollographql.apollo.exception.JsonEncodingException
import com.apollographql.apollo.exception.NoDataException
import com.apollographql.cache.normalized.watch
import dev.alvr.katana.core.domain.failures.Failure
import kotlinx.coroutines.flow.filterNot

fun Throwable.toFailure(
    network: Failure = Failure.Unknown,
    response: Failure = Failure.Unknown,
    cache: Failure = Failure.Unknown,
    unknown: Failure = Failure.Unknown,
): Failure =
    when (this) {
        is ApolloHttpException,
        is ApolloNetworkException,
        is DefaultApolloException -> network

        is CacheMissException,
        is HttpCacheMissException -> cache

        is JsonDataException,
        is JsonEncodingException,
        is NoDataException -> response

        else -> unknown
    }

suspend fun <D : Operation.Data> ApolloCall<D>.executeOrThrow(): ApolloResponse<D> {
    val response = execute()
    response.exception?.let { throw it }
    return response
}

fun <D : Query.Data> ApolloCall<D>.watchFiltered() = watch().filterNot { it.exception is CacheMissException }

val <V> V?.optional
    get(): Optional<V?> = Optional.presentIfNotNull(this)

val <V> V.present
    get(): Optional<V?> = Optional.present(this)

val <V> Either<*, V>.optional
    get(): Optional<V?> = Optional.presentIfNotNull(getOrNull())

val <V> Option<V>.optional
    get(): Optional<V?> = Optional.presentIfNotNull(getOrNull())
