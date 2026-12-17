package com.example.lab5.data

import com.example.lab5.data.model.Account
import com.example.lab5.data.model.Employee
import com.example.lab5.data.model.NewEmployeeRequest
import com.example.lab5.data.model.NewOrderRequest
import com.example.lab5.data.model.Order
import com.example.lab5.data.remote.ApiClient
import com.example.lab5.data.remote.LoginCredentials
import com.example.lab5.data.remote.PayrollApi
import retrofit2.HttpException
import java.io.IOException

/**
 * Único ponto de acesso aos dados do servidor.
 * O ecrã não precisa de saber que existe Retrofit nem HTTP.
 */
class PayrollRepository(private val api: PayrollApi = ApiClient.api) {

    /** Guarda as credenciais e confirma-as no servidor. Se falhar, a sessão é limpa. */
    suspend fun login(username: String, password: String): Account {
        ApiClient.credentials = LoginCredentials(username, password)
        return try {
            api.getCurrentAccount()
        } catch (exception: Exception) {
            logout()
            throw exception
        }
    }

    fun logout() {
        ApiClient.credentials = null
    }

    suspend fun getEmployees(): List<Employee> = api.getEmployees().employees

    suspend fun addEmployee(name: String, role: String): Employee =
        api.createEmployee(NewEmployeeRequest(name, role))

    suspend fun deleteEmployee(id: Long) {
        val response = api.deleteEmployee(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun getOrders(): List<Order> = api.getOrders().orders

    suspend fun addOrder(description: String): Order =
        api.createOrder(NewOrderRequest(description))

    suspend fun completeOrder(order: Order): Order {
        val completeLink = order.completeLink ?: error("Esta encomenda já não pode ser concluída.")
        return api.completeOrder(completeLink.href)
    }

    suspend fun cancelOrder(order: Order): Order {
        val cancelLink = order.cancelLink ?: error("Esta encomenda já não pode ser cancelada.")
        return api.cancelOrder(cancelLink.href)
    }
}

/** Converte um erro técnico numa mensagem simples para o utilizador. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Utilizador ou palavra-passe errados."
        403 -> "Sem permissão: esta ação é só para administradores (ADMIN)."
        404 -> "Não encontrado: talvez já tenha sido apagado."
        405 -> "Ação não permitida no estado atual da encomenda."
        else -> "Erro do servidor (HTTP ${code()})."
    }
    is IOException -> "Sem ligação ao servidor. Confirme que está a correr na porta 8080."
    else -> message ?: "Erro inesperado."
}
