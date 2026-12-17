package com.example.lab5.data.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/** Um link HATEOAS: só interessa o endereço (href). */
@Serializable
data class Link(val href: String = "")

@Serializable
data class Employee(
    val id: Long = 0,
    val name: String = "",
    val role: String = "",
)

@Serializable
data class Order(
    val id: Long = 0,
    val description: String = "",
    val status: OrderStatus = OrderStatus.IN_PROGRESS,
    @SerializedName("_links") val links: Map<String, Link>? = null,
) {
    /** Link para concluir; só existe se o servidor disser que a ação é possível. */
    val completeLink: Link? get() = links?.get("complete")

    /** Link para cancelar; só existe se o servidor disser que a ação é possível. */
    val cancelLink: Link? get() = links?.get("cancel")
}

@Serializable
enum class OrderStatus(val label: String) {
    IN_PROGRESS("Em curso"),
    COMPLETED("Concluída"),
    CANCELLED("Cancelada"),
}

/** Utilizador com sessão iniciada, devolvido por GET /me. */
@Serializable
data class Account(
    val username: String = "",
    val roles: List<String> = emptyList(),
) {
    val isAdmin: Boolean get() = "ADMIN" in roles
}

// ----- Corpos dos pedidos (o que o cliente envia) -----

@Serializable
data class NewEmployeeRequest(val name: String, val role: String)

@Serializable
data class NewOrderRequest(val description: String)

// ----- Respostas de listas no formato HAL: { "_embedded": { "employeeList": [...] } } -----

data class EmployeeListResponse(
    @SerializedName("_embedded") val embedded: EmbeddedEmployees?,
) {
    val employees: List<Employee> get() = embedded?.employeeList.orEmpty()
}

data class EmbeddedEmployees(val employeeList: List<Employee>)

data class OrderListResponse(
    @SerializedName("_embedded") val embedded: EmbeddedOrders?,
) {
    val orders: List<Order> get() = embedded?.orderList.orEmpty()
}

data class EmbeddedOrders(val orderList: List<Order>)
