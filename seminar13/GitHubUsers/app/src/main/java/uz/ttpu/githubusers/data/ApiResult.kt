package uz.ttpu.githubusers.data

import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data object NetworkError : ApiResult<Nothing>()
    data class HttpError(val code: Int) : ApiResult<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(call())
    } catch (e: IOException) {
        ApiResult.NetworkError
    } catch (e: HttpException) {
        ApiResult.HttpError(e.code())
    }
