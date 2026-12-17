package com.example.lab5.data

import com.example.lab5.data.model.Account
import com.example.lab5.data.model.Employee
import com.example.lab5.data.model.Order
import com.example.lab5.data.remote.SupabasePayrollRepository
import retrofit2.HttpException
import java.io.IOException

class PayrollRepository(
    private val remoto: SupabasePayrollRepository = SupabasePayrollRepository()
) {
    private var contaAtual: Account? = null

    suspend fun login(username: String, password: String): Account {
        val account = remoto.login(username.trim(), password)
        contaAtual = account
        return account
    }

    fun logout() {
        contaAtual = null
    }

    fun contaAtual(): Account? = contaAtual

    suspend fun getEmployees(): List<Employee> = remoto.getEmployees()

    suspend fun addEmployee(name: String, role: String): Employee =
        remoto.addEmployee(name.trim(), role.trim())

    suspend fun deleteEmployee(id: Long) {
        remoto.deleteEmployee(id)
    }

    suspend fun getOrders(): List<Order> = remoto.getOrders()

    suspend fun addOrder(description: String): Order =
        remoto.addOrder(description.trim())

    suspend fun completeOrder(order: Order): Order = remoto.completeOrder(order)

    suspend fun cancelOrder(order: Order): Order = remoto.cancelOrder(order)
}

fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Utilizador ou palavra-passe errados."
        403 -> "Sem permissão para esta ação."
        404 -> "Não encontrado."
        405 -> "Ação não permitida no estado atual."
        else -> "Erro do servidor (HTTP ${code()})."
    }
    is IOException -> "Sem ligação. Verifique a internet/URL do Supabase."
    is IllegalArgumentException -> message ?: "Dados inválidos."
    else -> message ?: "Erro inesperado: ${this::class.simpleName}"
}
