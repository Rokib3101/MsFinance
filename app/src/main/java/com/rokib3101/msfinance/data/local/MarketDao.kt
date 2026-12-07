package com.rokib3101.msfinance.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketDao {
    @Query("SELECT * FROM market_lists ORDER BY createdAt DESC")
    fun getMarketListsFlow(): Flow<List<MarketListEntity>>

    @Query("SELECT * FROM market_lists ORDER BY createdAt DESC")
    suspend fun getMarketLists(): List<MarketListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketList(list: MarketListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketLists(lists: List<MarketListEntity>)

    @Query("DELETE FROM market_lists WHERE id = :id")
    suspend fun deleteMarketListById(id: String)

    @Query("DELETE FROM market_lists")
    suspend fun clearMarketLists()

    // Market Items
    @Query("SELECT * FROM market_items WHERE listId = :listId")
    fun getItemsForListFlow(listId: String): Flow<List<MarketItemEntity>>

    @Query("SELECT * FROM market_items WHERE listId = :listId")
    suspend fun getItemsForList(listId: String): List<MarketItemEntity>

    @Query("SELECT * FROM market_items")
    suspend fun getAllMarketItems(): List<MarketItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketItem(item: MarketItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketItems(items: List<MarketItemEntity>)

    @Update
    suspend fun updateMarketItem(item: MarketItemEntity)

    @Query("DELETE FROM market_items WHERE id = :id")
    suspend fun deleteMarketItemById(id: String)

    @Query("DELETE FROM market_items WHERE listId = :listId")
    suspend fun deleteItemsForList(listId: String)

    @Query("DELETE FROM market_items")
    suspend fun clearMarketItems()
}
