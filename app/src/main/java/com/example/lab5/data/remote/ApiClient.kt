package com.example.lab5.data.remote

import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Nome de utilizador e palavra-passe escritos no ecrã de login. */
data class LoginCredentials(val username: String, val password: String)

/**
 * Cria o cliente Retrofit e guarda as credenciais da sessão atual.
 */
object ApiClient {

    /** 10.0.2.2 é o endereço do computador visto a partir do emulador Android. */
    private const val BASE_URL = "http://10.0.2.2:8080/"

    /** Credenciais usadas em todos os pedidos; null = sem sessão iniciada. */
    @Volatile
    var credentials: LoginCredentials? = null

    val api: PayrollApi by lazy {
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(BasicAuthInterceptor())
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PayrollApi::class.java)
    }

    /**
     * Junta o cabeçalho "Authorization: Basic ..." a cada pedido quando há sessão iniciada.
     */
    private class BasicAuthInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val currentCredentials = credentials ?: return chain.proceed(chain.request())

            val authorizedRequest = chain.request().newBuilder()
                .header("Authorization", Credentials.basic(currentCredentials.username, currentCredentials.password))
                .build()

            return chain.proceed(authorizedRequest)
        }
    }
}
