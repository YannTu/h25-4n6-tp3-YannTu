package ca.cem.tp1clientandroid.http

import org.kickmyb.transfer.AddTaskRequest
import org.kickmyb.transfer.HomeItemResponse
import org.kickmyb.transfer.SigninRequest
import org.kickmyb.transfer.SigninResponse
import org.kickmyb.transfer.SignupRequest
import org.kickmyb.transfer.TaskDetailResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface Service {
    @POST("api/id/signup")
    fun signup(@Body signupRequest: SignupRequest): Call<SigninResponse>

    @POST("api/id/signin")
    fun signin(@Body signupRequest: SigninRequest): Call<SigninResponse>

    @POST("api/add")
    fun addTask(@Body addTaskRequest: AddTaskRequest): Call<String>

    @GET("api/home")
    fun getList(): Call<List<HomeItemResponse>>

    @POST("api/id/signout")
    fun signout(): Call<String>

    @GET("api/detail/{id}")
    fun getDetail(@Path("id") id: Long): Call<TaskDetailResponse>

    @GET("api/progress/{id}/{valeur}")
    fun getProgress(@Path("id") id: Long, @Path("valeur") valeur: Int): Call<String>

    @DELETE("api/delete/{taskID}")
    fun deleteTask(@Path("taskID") id: Long): Call<String>
}