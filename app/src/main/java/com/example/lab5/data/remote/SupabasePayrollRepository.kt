package com.example.lab5.data.remote

import com.example.lab5.data.model.Account
import com.example.lab5.data.model.Employee
import com.example.lab5.data.model.Order
import com.example.lab5.data.model.OrderStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
private data class EmployeeRow(val id: Long? = null, val name: String = "", val role: String = "")

@Serializable
private data class OrderRow(val id: Long? = null, val description: String = "", val status: String = "IN_PROGRESS")

@Serializable
private data class UserRow(val username: String = "", val password: String = "", val role: String = "USER")

class SupabasePayrollRepository {
    private val employeesTable get() = supabase.from("employees")
    private val ordersTable get() = supabase.from("orders")
    private val usersTable get() = supabase.from("users")

    suspend fun login(username: String, password: String): Account {
        val users = usersTable.select {
            filter {
                eq("username", username)
                eq("password", password)
            }
        }.decodeList<UserRow>()

        val user = users.firstOrNull() ?: throw IllegalArgumentException("Utilizador ou palavra-passe errados.")
        val roles = if (user.role.uppercase() == "ADMIN") listOf("USER", "ADMIN") else listOf("USER")
        return Account(username = user.username, roles = roles)
    }

    suspend fun getEmployees(): List<Employee> {
        return employeesTable.select().decodeList<EmployeeRow>()
            .map { Employee(id = it.id ?: 0, name = it.name, role = it.role) }
            .sortedBy { it.id }
    }

    suspend fun addEmployee(name: String, role: String): Employee {
        val inserted = employeesTable.insert(EmployeeRow(name = name, role = role)) {
            select()
        }.decodeSingle<EmployeeRow>()
        return Employee(id = inserted.id ?: 0, name = inserted.name, role = inserted.role)
    }

    suspend fun deleteEmployee(id: Long) {
        employeesTable.delete {
            filter { eq("id", id) }
        }
    }

    suspend fun getOrders(): List<Order> {
        return ordersTable.select().decodeList<OrderRow>()
            .map { it.toOrder() }
            .sortedBy { it.id }
    }

    suspend fun addOrder(description: String): Order {
        val inserted = ordersTable.insert(OrderRow(description = description, status = "IN_PROGRESS")) {
            select()
        }.decodeSingle<OrderRow>()
        return inserted.toOrder()
    }

    suspend fun completeOrder(order: Order): Order {
        ordersTable.update({ set("status", "COMPLETED") }) {
            filter { eq("id", order.id) }
        }
        return order.copy(status = OrderStatus.COMPLETED)
    }

    suspend fun cancelOrder(order: Order): Order {
        ordersTable.update({ set("status", "CANCELLED") }) {
            filter { eq("id", order.id) }
        }
        return order.copy(status = OrderStatus.CANCELLED)
    }

    private fun OrderRow.toOrder(): Order {
        val st = runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.IN_PROGRESS)
        return Order(id = id ?: 0, description = description, status = st, links = null)
    }
}
