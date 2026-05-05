package com.example.jabalnafusa.viewmodel

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jabalnafusa.data.*
import com.example.jabalnafusa.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductViewModel : ViewModel() {

    // ===============================
    // STATE
    // ===============================

    var products by mutableStateOf<List<ProductEntity>>(emptyList())
        private set

    var lookupResult by mutableStateOf<ProductWithHistory?>(null)
        private set

    var isSyncing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Cache for fast repeated barcode lookups
    private val historyCache = mutableMapOf<String, ProductWithHistory>()

    // ===============================
    // SYNC ALL PRODUCTS FROM API
    // ===============================

    fun syncAllProducts(context: Context) {
        viewModelScope.launch {
            isSyncing = true
            errorMessage = null

            try {
                val db = AppDatabase.getDatabase(context)
                val dao = db.productDao()

                val pageSize = 50000
                var currentPage = 1
                val allProducts = mutableListOf<com.example.jabalnafusa.network.Product>()

                // -----------------------------
                // STEP 1: Download first
                // -----------------------------
                while (true) {
                    val response = RetrofitClient.api.getProducts(
                        page = currentPage,
                        size = pageSize
                    )

                    val pageList = response.data
                    if (pageList.isEmpty()) break

                    allProducts.addAll(pageList)

                    if (pageList.size < pageSize) break
                    currentPage++
                }

                if (allProducts.isEmpty()) {
                    throw Exception("No data received")
                }

                // -----------------------------
                // STEP 2: Save safely
                // -----------------------------
                withContext(Dispatchers.IO) {

                    dao.clearPurchaseHistory()
                    dao.clearProducts()

                    dao.insertAll(
                        allProducts.map { product ->
                            ProductEntity(
                                barcode = product.barcode.trim(),
                                name = product.name,
                                retail_price = product.retail_price,
                                units = product.units,
                                last_cost = product.last_cost,
                                quantity = product.quantity
                            )
                        }
                    )

                    dao.insertPurchaseHistory(
                        allProducts.flatMap { product ->
                            product.purchase_history.map { history ->
                                PurchaseHistoryEntity(
                                    barcode = product.barcode.trim(),
                                    wholesale_price = history.wholesale_price,
                                    supplier_name = history.supplier_name,
                                    purchase_date = history.purchase_date
                                )
                            }
                        }
                    )
                }

                historyCache.clear()
                loadAllProducts(context)

            } catch (e: Exception) {
                errorMessage = "Sync failed. Old data preserved.\n${e.message}"
            } finally {
                isSyncing = false
            }
        }
    }

    // ===============================
    // LOAD ALL PRODUCTS (OFFLINE)
    // ===============================

    fun loadAllProducts(context: Context) {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            products = withContext(Dispatchers.IO) {
                db.productDao().getAllProducts()
            }
        }
    }

    // ===============================
    // OFFLINE BARCODE LOOKUP
    // ===============================

    fun lookupOffline(context: Context, barcode: String) {
        viewModelScope.launch {

            val cleanBarcode = barcode.trim()

            // Return cached result instantly
            historyCache[cleanBarcode]?.let {
                lookupResult = it
                return@launch
            }

            val db = AppDatabase.getDatabase(context)
            val dao = db.productDao()

            val product = withContext(Dispatchers.IO) {
                dao.getProductByBarcode(cleanBarcode)
            }

            val history = withContext(Dispatchers.IO) {
                dao.getPurchaseHistory(cleanBarcode)
            }

            val result = product?.let {
                ProductWithHistory(it, history)
            }

            result?.let {
                historyCache[cleanBarcode] = it
            }

            lookupResult = result
        }
    }

    // ===============================
    // SAFE HISTORY FETCH FOR LIST
    // ===============================

    suspend fun getHistoryByBarcode(
        context: Context,
        barcode: String
    ): List<PurchaseHistoryEntity> {

        val cleanBarcode = barcode.trim()

        val db = AppDatabase.getDatabase(context)
        val dao = db.productDao()

        return withContext(Dispatchers.IO) {
            dao.getPurchaseHistory(cleanBarcode)
        }
    }

    // ===============================
    // CLEAR LOOKUP
    // ===============================

    fun clearLookup() {
        lookupResult = null
    }
}