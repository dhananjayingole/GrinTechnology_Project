package eu.tutorials.grintechnology_project.data.remote


import eu.tutorials.grintechnology_project.data.model.UsersResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ReqresApi {
    @GET("api/users")
    suspend fun getUsers(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): UsersResponse
}