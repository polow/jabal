package com.example.jabalnafusa.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseHistory(history: List<PurchaseHistoryEntity>)

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM purchase_history WHERE barcode = :barcode ORDER BY purchase_date DESC")
    suspend fun getPurchaseHistory(barcode: String): List<PurchaseHistoryEntity>

    @Query("DELETE FROM purchase_history")
    suspend fun clearPurchaseHistory()

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("SELECT * FROM products ORDER BY name ASC")
    suspend fun getAllProducts(): List<ProductEntity>
}