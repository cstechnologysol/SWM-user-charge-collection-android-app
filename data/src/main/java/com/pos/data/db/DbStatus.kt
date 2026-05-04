package com.pos.data.db

sealed class DbStatus<out T> {
    data class Success<T>(val value: T) : DbStatus<T>()
    data class Failure<T>(val message: String?) : DbStatus<T>()
}