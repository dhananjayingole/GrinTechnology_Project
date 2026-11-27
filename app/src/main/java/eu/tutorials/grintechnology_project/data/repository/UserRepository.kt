package eu.tutorials.grintechnology_project.data.repository

import eu.tutorials.grintechnology_project.data.model.UsersResponse
import eu.tutorials.grintechnology_project.data.remote.ReqresApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class UserRepository(private val api: ReqresApi) {
    suspend fun getUsers(page: Int): Result<UsersResponse> =
        try {
            Result.success(api.getUsers(page = page, perPage = PAGE_SIZE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }

    private fun Throwable.toUserMessage(): String = when (this) {
        is HttpException -> when (code()) {
            401, 403 -> "Access denied. Check your reqres.in API key."
            429 -> "Too many requests. Please try again later."
            else -> "Server error (${code()})"
        }
        is IOException -> "No internet connection"
        else -> localizedMessage ?: "Something went wrong"
    }

    companion object {
        const val PAGE_SIZE = 5
    }
}