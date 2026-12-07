package com.lukic.weatherapp.core.model.result

/**
 * Outcome of a data operation with a typed [error] instead of an exception.
 */
sealed interface DataResult<out D, out E : DataError> {
    data class Success<out D>(val data: D) : DataResult<D, Nothing>

    data class Failure<out E : DataError>(val error: E) : DataResult<Nothing, E>
}

/** A result that carries no data on success. */
typealias EmptyResult<E> = DataResult<Unit, E>
