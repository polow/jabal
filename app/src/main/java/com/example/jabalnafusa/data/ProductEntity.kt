package com.example.jabalnafusa.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val barcode: String,
    val name: String,
    val retail_price: Double,
    val units: Double,
    val quantity: Double, // NEW
    val last_cost: Double
)