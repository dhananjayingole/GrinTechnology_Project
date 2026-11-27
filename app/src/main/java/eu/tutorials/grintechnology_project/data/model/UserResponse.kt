package eu.tutorials.grintechnology_project.data.model

import com.google.gson.annotations.SerializedName

data class UsersResponse(
    val page: Int,
    @SerializedName("per_page") val perPage: Int,
    val total: Int,
    @SerializedName("total_pages") val totalPages: Int,
    val data: List<User>
)