package com.example.studentfood.domain.model.common

@JvmRecord
data class Resource<T>(@JvmField val status: Status?, val data: T?, @JvmField val message: String?) {
    enum class Status {
        LOADING,
        SUCCESS,
        ERROR
    }

    companion object {
        @JvmStatic
        fun <T> loading(): Resource<T?> {
            return Resource<T?>(Status.LOADING, null, null)
        }

        @JvmStatic
        fun <T> success(data: T?): Resource<T?> {
            return Resource<T?>(Status.SUCCESS, data, null)
        }

        @JvmStatic
        fun <T> error(message: String?): Resource<T?> {
            return Resource<T?>(Status.ERROR, null, message)
        }
    }
}