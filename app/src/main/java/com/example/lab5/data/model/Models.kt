package com.example.lab5.data.model

import com.google.gson.annotations.SerializedName

/** Um link HATEOAS: só interessa o endereço (href). */
data class Link(val href: String)

data class Employee(
    val id: Long,
    val name: String,
    val role: String,
)

data class Order(
    val id: Long,
    val description: String,
    val status: OrderStatus,
    @SerializedName("_links") val links: Map<String, Link>?,
) {
    /** Link para concluir; só existe se o servidor disser que a ação é possível. */
    val completeLink: Link? get() = links?.get("complete")

    /** Link para cancelar; só existe se o servidor disser que a ação é possível. */
    val cancelLink: Link? get() = links?.get("cancel")
}

enum class OrderStatus(val label: String) {
    IN_PROGRESS("Em curso"),
    COMPLETED("Concluída"),
    CANCELLED("Cancelada"),
}

/** Utilizador com sessão iniciada, devolvido por GET /me. */
data class Account(
    val username: String,
    val roles: List<String>,
) {
    val isAdmin: Boolean get() = "ADMIN" in roles
}

// ----- Corpos dos pedidos (o que o cliente envia) -----

data class NewEmployeeRequest(val name: String, val role: String)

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
