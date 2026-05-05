package com.example.jabalnafusa.data

data class ProductWithHistory(
    val product: ProductEntity,
    val history: List<PurchaseHistoryEntity>
)