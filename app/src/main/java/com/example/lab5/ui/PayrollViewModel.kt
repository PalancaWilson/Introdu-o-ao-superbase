package com.example.lab5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.PayrollRepository
import com.example.lab5.data.model.Account
import com.example.lab5.data.model.Employee
import com.example.lab5.data.model.Order
import com.example.lab5.data.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tudo o que o ecrã precisa de mostrar, num só objeto. */
data class PayrollUiState(
    val account: Account? = null,
    val employees: List<Employee> = emptyList(),
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
)

/**
 * Faz a ponte entre os ecrãs e o repositório.
 * Os ecrãs só leem o estado e chamam estas funções; nunca falam com a rede diretamente.
 */
class PayrollViewModel(
    private val repository: PayrollRepository = PayrollRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(PayrollUiState())
    val uiState: StateFlow<PayrollUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) = runRequest {
        val account = repository.login(username.trim(), password)
        _uiState.update { it.copy(account = account) }
        loadAll()
    }

    fun logout() {
        repository.logout()
        _uiState.value = PayrollUiState()
    }

    fun refresh() = runRequest { loadAll() }

    fun addEmployee(name: String, role: String) = runRequest {
        repository.addEmployee(name.trim(), role.trim())
        loadAll()
        showMessage("Funcionário adicionado.")
    }

    fun deleteEmployee(employee: Employee) = runRequest {
        repository.deleteEmployee(employee.id)
        loadAll()
        showMessage("Funcionário ${employee.name} apagado.")
    }

    fun addOrder(description: String) = runRequest {
        repository.addOrder(description.trim())
        loadAll()
        showMessage("Encomenda criada.")
    }

    fun completeOrder(order: Order) = runRequest {
        repository.completeOrder(order)
        loadAll()
        showMessage("Encomenda concluída.")
    }

    fun cancelOrder(order: Order) = runRequest {
        repository.cancelOrder(order)
        loadAll()
        showMessage("Encomenda cancelada.")
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private suspend fun loadAll() {
        val employees = repository.getEmployees()
        val orders = repository.getOrders()
        _uiState.update { it.copy(employees = employees, orders = orders) }
    }

    private fun showMessage(text: String) {
        _uiState.update { it.copy(message = text) }
    }

    /** Mostra o indicador de carregamento, corre o pedido e trata qualquer erro. */
    private fun runRequest(request: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                request()
            } catch (exception: Exception) {
                showMessage(exception.toUserMessage())
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
