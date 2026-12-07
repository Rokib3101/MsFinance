package com.rokib3101.msfinance.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ComparatorDao {
    @Query("SELECT * FROM comparator_lists ORDER BY createdAt DESC")
    fun getComparatorListsFlow(): Flow<List<ComparatorListEntity>>

    @Query("SELECT * FROM comparator_lists ORDER BY createdAt DESC")
    suspend fun getComparatorLists(): List<ComparatorListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparatorList(list: ComparatorListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparatorLists(lists: List<ComparatorListEntity>)

    @Query("DELETE FROM comparator_lists WHERE id = :id")
    suspend fun deleteComparatorListById(id: String)

    @Query("DELETE FROM comparator_lists")
    suspend fun clearComparatorLists()

    // Comparator Items
    @Query("SELECT * FROM comparator_items WHERE listId = :listId")
    fun getItemsForListFlow(listId: String): Flow<List<ComparatorItemEntity>>

    @Query("SELECT * FROM comparator_items WHERE listId = :listId")
    suspend fun getItemsForList(listId: String): List<ComparatorItemEntity>

    @Query("SELECT * FROM comparator_items")
    suspend fun getAllComparatorItems(): List<ComparatorItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparatorItem(item: ComparatorItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparatorItems(items: List<ComparatorItemEntity>)

    @Update
    suspend fun updateComparatorItem(item: ComparatorItemEntity)

    @Query("DELETE FROM comparator_items WHERE id = :id")
    suspend fun deleteComparatorItemById(id: String)

    @Query("DELETE FROM comparator_items WHERE listId = :listId")
    suspend fun deleteItemsForList(listId: String)

    @Query("DELETE FROM comparator_items")
    suspend fun clearComparatorItems()
}
