package io.github.lockekk.blueboard.domain.resources

data class Result<T> (
    val value: T,
    val message: String
)