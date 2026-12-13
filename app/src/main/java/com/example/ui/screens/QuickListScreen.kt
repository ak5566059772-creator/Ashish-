package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.HisabViewModel
import java.util.*

data class QuickItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: Double
)

@Composable
fun QuickListScreen(
    viewModel: HisabViewModel,
    onNavigateToLedger: () -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var itemAmount by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<QuickItem>() }

    var billTitle by remember { mutableStateOf("Grocery Bill") }

    val totalSum = items.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "सामान जोड़ें (Add Items to List)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = billTitle,
                    onValueChange = { billTitle = it },
                    label = { Text("बिल शीर्षक (Bill Title)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("आइटम नाम (Item)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = itemAmount,
                        onValueChange = { itemAmount = it },
                        label = { Text("₹") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    Button(
                        onClick = {
                            val amt = itemAmount.toDoubleOrNull() ?: 0.0
                            if (itemName.isNotBlank() && amt > 0) {
                                items.add(QuickItem(name = itemName.trim(), amount = amt))
                                itemName = ""
                                itemAmount = ""
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("कुल आइटम (Items): ${items.size}", fontSize = 12.sp)
                    Text("₹${formatAmt(totalSum)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                Button(
                    onClick = {
                        if (items.isNotEmpty() && totalSum > 0) {
                            val fullTitle = "$billTitle (${items.size} items)"
                            viewModel.addTransaction(
                                title = fullTitle,
                                amount = totalSum,
                                type = "DEBIT",
                                category = "Shopping"
                            )
                            items.clear()
                            onNavigateToLedger()
                        }
                    },
                    enabled = items.isNotEmpty()
                ) {
                    Text("खाते में सेव करें")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "आइटम सूची (Items List):",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("सूची खाली है (List is empty)", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.name, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("₹${formatAmt(item.amount)}", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { items.remove(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatAmt(d: Double): String {
    return if (d == d.toLong().toDouble()) {
        d.toLong().toString()
    } else {
        String.format("%.2f", d)
    }
}
