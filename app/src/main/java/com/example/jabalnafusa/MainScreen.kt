package com.example.jabalnafusa.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jabalnafusa.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    context: Context,
    viewModel: ProductViewModel = viewModel(),
    onNavigateToProducts: () -> Unit
) {
    var barcodeInput by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }

    val lookupResult = viewModel.lookupResult

    // Force RTL for Arabic
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // Title
            Text(
                "منظومة جبل نفوسة لمواد التنظيف",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Button: Show all products
            Button(
                onClick = onNavigateToProducts,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("عرض كل المنتجات")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barcode input + buttons
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    OutlinedTextField(
                        value = barcodeInput,
                        onValueChange = { barcodeInput = it },
                        label = { Text("ادخل الباركود") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = { showScanner = true }) {
                            Text("مسح الباركود")
                        }

                        Button(onClick = { viewModel.lookupOffline(context, barcodeInput) }) {
                            Text("بحث الباركود")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lookup Result
            lookupResult?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("اسم المنتج: ${result.product.name}", fontWeight = FontWeight.Bold)
                        Text("سعر البيع: ${result.product.retail_price}")
                        Text("آخر سعر شراء: ${result.product.last_cost}")
                        Text("الكمية: ${result.product.quantity}")

                        Spacer(modifier = Modifier.height(8.dp))

                        if (result.history.isNotEmpty()) {
                            Text("آخر عمليات الشراء:", fontWeight = FontWeight.Bold)
                            result.history.forEach { h ->
                                Text("• ${h.supplier_name} - ${h.wholesale_price} - ${h.purchase_date}")
                            }
                        } else {
                            Text("لا يوجد عمليات شراء")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sync Button + Loading
            Button(
                onClick = { viewModel.syncAllProducts(context) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isSyncing
            ) {
                Text("مزامنة كل المنتجات")
            }

            if (viewModel.isSyncing) {
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(
                    "جاري المزامنة، الرجاء الانتظار...",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Error message
            viewModel.errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text("خطأ: $it", color = Color.Red)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("إجمالي عدد المنتجات: ${viewModel.products.size}")
        }

        // Fullscreen Scanner
        if (showScanner) {
            BarcodeScannerScreen { scannedCode ->
                barcodeInput = scannedCode
                showScanner = false
                viewModel.lookupOffline(context, scannedCode)
            }
        }
    }
}