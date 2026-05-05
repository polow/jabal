package com.example.jabalnafusa.data

data class Product(
    val barcode: String,
    val name: String,
    val retail_price: Double,
    val units: Double,
    val last_cost: Double?,
    val wholesale_price: Double?,
    val supplier_name: String?,
    val quantity: Double, // NEW
    val purchase_date: String?
)