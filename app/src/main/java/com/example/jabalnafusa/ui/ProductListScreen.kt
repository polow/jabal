package com.example.jabalnafusa.ui

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jabalnafusa.ScanActivity
import com.example.jabalnafusa.data.ProductEntity
import com.example.jabalnafusa.data.PurchaseHistoryEntity
import com.example.jabalnafusa.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductViewModel = viewModel()
) {

    val context = LocalContext.current
    val products = viewModel.products
    val isSyncing = viewModel.isSyncing

    var searchQuery by remember { mutableStateOf("") }

    // Load products once
    LaunchedEffect(Unit) {
        viewModel.loadAllProducts(context)
    }

    // Barcode scanner launcher
    val scanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra("SCAN_RESULT")
            barcode?.let { searchQuery = it }
        }
    }

    // Filter products safely
    val filteredProducts = remember(products, searchQuery) {
        products.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.barcode.contains(searchQuery, ignoreCase = true)
        }
    }

    // Force RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // 🔍 Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("بحث بالاسم أو الباركود") },
                singleLine = true,
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }

                        IconButton(onClick = {
                            val intent = Intent(context, ScanActivity::class.java)
                            scanLauncher.launch(intent)
                        }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Scan")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isSyncing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {

                LazyColumn {
                    items(
                        items = filteredProducts,
                        key = { it.barcode } // 🔥 important for correct recycling
                    ) { product ->

                        ProductCard(
                            product = product,
                            viewModel = viewModel
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    viewModel: ProductViewModel
) {

    val context = LocalContext.current

    var history by remember { mutableStateOf<List<PurchaseHistoryEntity>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    // ✅ Correct: fetch history safely per product
    LaunchedEffect(product.barcode) {
        history = viewModel.getHistoryByBarcode(context, product.barcode)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "الباركود: ${product.barcode}",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "السعر: ${String.format("%.2f", product.retail_price)} دينار",
                fontWeight = FontWeight.Bold,
                color = if (product.quantity > 0)
                    Color(0xFF2E7D32)
                else
                    Color.Red
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "الكمية: ${String.format("%.0f", product.quantity)}",
                fontWeight = FontWeight.Bold
            )

            // 🔽 Purchase History Section
            if (expanded && history.isNotEmpty()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "آخر عمليات الشراء:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )

                history.take(3).forEach { h ->
                    val date = h.purchase_date.substringBefore("T")
                    Text(
                        "$date - ${h.supplier_name} - ${
                            String.format("%.2f", h.wholesale_price)
                        } دينار"
                    )
                }
            }

            if (history.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (expanded)
                        "اضغط لإخفاء التفاصيل"
                    else
                        "اضغط لرؤية آخر عمليات الشراء",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}