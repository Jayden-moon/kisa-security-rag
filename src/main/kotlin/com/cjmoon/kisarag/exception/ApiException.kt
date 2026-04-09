package com.cjmoon.kisarag.exception

class ApiException(
    val errorCode: ErrorCode,
    override val message: String = errorCode.defaultMessage,
    override val cause: Throwable? = null
) : RuntimeException(message, cause)