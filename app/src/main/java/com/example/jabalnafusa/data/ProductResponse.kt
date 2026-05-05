package com.example.jabalnafusa.network

data class ProductResponse(
    val page: Int,
    val size: Int,
    val count: Int,
    val data: List<Product>
)

data class Product(
    val barcode: String,
    val name: String,
    val retail_price: Double,
    val units: Double,
    val last_cost: Double,
    val quantity: Double, // NEW
    val purchase_history: List<PurchaseHistory>
)

data class PurchaseHistory(
    val wholesale_price: Double,
    val supplier_name: String,
    val purchase_date: String
)
