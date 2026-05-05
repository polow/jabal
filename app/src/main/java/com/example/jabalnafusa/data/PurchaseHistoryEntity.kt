package com.example.jabalnafusa.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchase_history")
data class PurchaseHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val barcode: String,
    val wholesale_price: Double,
    val supplier_name: String,
    val purchase_date: String
)