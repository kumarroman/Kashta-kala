package com.kashtakala.assistant.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import com.kashtakala.assistant.data.model.PortfolioItem
import com.kashtakala.assistant.data.model.Quotation
import kotlinx.coroutines.flow.Flow

@Dao
interface KashtaKalaDao {
    @Insert
    suspend fun insertQuotation(quotation: Quotation)

    @Query("SELECT * FROM quotations ORDER BY date DESC")
    fun getAllQuotations(): Flow<List<Quotation>>

    @Insert
    suspend fun insertPortfolioItem(item: PortfolioItem)

    @Query("SELECT * FROM portfolio_items ORDER BY id DESC")
    fun getAllPortfolioItems(): Flow<List<PortfolioItem>>
}

@Database(entities = [Quotation::class, PortfolioItem::class], version = 1)
abstract class KashtaKalaDatabase : RoomDatabase() {
    abstract fun dao(): KashtaKalaDao
}
