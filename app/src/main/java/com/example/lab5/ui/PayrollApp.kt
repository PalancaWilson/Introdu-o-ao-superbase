package com.example.lab5.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab5.ui.screens.EmployeesScreen
import com.example.lab5.ui.screens.LoginScreen
import com.example.lab5.ui.screens.OrdersScreen

private val TAB_TITLES = listOf("Funcionários", "Encomendas")

/**
 * Ecrã raiz: mostra o login enquanto não há sessão, e depois os separadores.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollApp(viewModel: PayrollViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { text ->
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    val account = uiState.account

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (account != null) {
                TopAppBar(
                    title = { Text("Olá, ${account.username}") },
                    actions = {
                        TextButton(onClick = viewModel::refresh) { Text("Atualizar") }
                        TextButton(onClick = viewModel::logout) { Text("Sair") }
                    },
                )
            }
        },
    ) { innerPadding ->
        if (account == null) {
            LoginScreen(
                isLoading = uiState.isLoading,
                onLogin = viewModel::login,
                modifier = Modifier.padding(innerPadding),
            )
            return@Scaffold
        }

        Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                TAB_TITLES.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (selectedTab) {
                0 -> EmployeesScreen(
                    employees = uiState.employees,
                    canDelete = account.isAdmin,
                    onAddEmployee = viewModel::addEmployee,
                    onDeleteEmployee = viewModel::deleteEmployee,
                )
                else -> OrdersScreen(
                    orders = uiState.orders,
                    onAddOrder = viewModel::addOrder,
                    onCompleteOrder = viewModel::completeOrder,
                    onCancelOrder = viewModel::cancelOrder,
                )
            }
        }
    }
}
