package com.vagus.connectx.data.remote
import com.vagus.connectx.data.model.SearchUsersResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
interface UserApi {
    @GET("api/users/search")
    suspend fun searchUsers(
        @Header("Authorization") token: String,
        @Query("search") search: String
    ): SearchUsersResponse
}
