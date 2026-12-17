package com.example.lab5.data.remote

import com.example.lab5.data.model.Account
import com.example.lab5.data.model.Employee
import com.example.lab5.data.model.EmployeeListResponse
import com.example.lab5.data.model.NewEmployeeRequest
import com.example.lab5.data.model.NewOrderRequest
import com.example.lab5.data.model.Order
import com.example.lab5.data.model.OrderListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Url

/**
 * Pedidos HTTP ao servidor REST. O Retrofit gera o código a partir destas anotações.
 */
interface PayrollApi {

    @GET("me")
    suspend fun getCurrentAccount(): Account

    @GET("employees")
    suspend fun getEmployees(): EmployeeListResponse

    @POST("employees")
    suspend fun createEmployee(@Body request: NewEmployeeRequest): Employee

    @DELETE("employees/{id}")
    suspend fun deleteEmployee(@Path("id") id: Long): Response<Unit>

    @GET("orders")
    suspend fun getOrders(): OrderListResponse

    @POST("orders")
    suspend fun createOrder(@Body request: NewOrderRequest): Order

    /** Segue o link "complete" que veio do servidor (HATEOAS): o cliente não monta o URL. */
    @PUT
    suspend fun completeOrder(@Url completeLink: String): Order

    /** Segue o link "cancel" que veio do servidor (HATEOAS). */
    @DELETE
    suspend fun cancelOrder(@Url cancelLink: String): Order
}
