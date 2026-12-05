package uz.ttpu.notesroom.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

data class UserDto(
    val id: Long,
    val login: String,
    @SerializedName("avatar_url") val avatarUrl: String?
)

interface GitHubService {
    @GET("/users")
    suspend fun users(@Query("per_page") perPage: Int = 5): List<UserDto>
}
