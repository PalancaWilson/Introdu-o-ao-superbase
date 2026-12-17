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
import com.example.lab5.data.model.Order

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onAddOrder: (description: String) -> Unit,
    onCompleteOrder: (Order) -> Unit,
    onCancelOrder: (Order) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        NewOrderForm(onAddOrder = onAddOrder)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            items(orders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    onComplete = { onCompleteOrder(order) },
                    onCancel = { onCancelOrder(order) },
                )
            }
        }
    }
}

@Composable
private fun NewOrderForm(onAddOrder: (description: String) -> Unit) {
    var description by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descrição da encomenda") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                onAddOrder(description)
                description = ""
            },
            enabled = description.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Criar encomenda")
        }
    }
}

/**
 * Os botões "Concluir" e "Cancelar" só aparecem se o servidor enviou os links
 * correspondentes (HATEOAS). O cliente não precisa de conhecer as regras de estado.
 */
@Composable
private fun OrderCard(order: Order, onComplete: () -> Unit, onCancel: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(order.description, style = MaterialTheme.typography.titleMedium)
                Text("#${order.id} · ${order.status.label}", style = MaterialTheme.typography.bodyMedium)
            }
            if (order.completeLink != null) {
                TextButton(onClick = onComplete) { Text("Concluir") }
            }
            if (order.cancelLink != null) {
                TextButton(onClick = onCancel) { Text("Cancelar") }
            }
        }
    }
}
