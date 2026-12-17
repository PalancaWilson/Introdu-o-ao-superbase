package com.example.lab5.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab5.data.model.Employee

@Composable
fun EmployeesScreen(
    employees: List<Employee>,
    canDelete: Boolean,
    onAddEmployee: (name: String, role: String) -> Unit,
    onDeleteEmployee: (Employee) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        NewEmployeeForm(onAddEmployee = onAddEmployee)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            items(employees, key = { it.id }) { employee ->
                EmployeeCard(
                    employee = employee,
                    canDelete = canDelete,
                    onDelete = { onDeleteEmployee(employee) },
                )
            }
        }
    }
}

@Composable
private fun NewEmployeeForm(onAddEmployee: (name: String, role: String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nome completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = role,
            onValueChange = { role = it },
            label = { Text("Função") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                onAddEmployee(name, role)
                name = ""
                role = ""
            },
            enabled = name.isNotBlank() && role.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Adicionar funcionário")
        }
    }
}

@Composable
private fun EmployeeCard(employee: Employee, canDelete: Boolean, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(employee.name, style = MaterialTheme.typography.titleMedium)
                Text("#${employee.id} · ${employee.role}", style = MaterialTheme.typography.bodyMedium)
            }
            if (canDelete) {
                TextButton(onClick = onDelete) { Text("Apagar") }
            }
        }
    }
}
