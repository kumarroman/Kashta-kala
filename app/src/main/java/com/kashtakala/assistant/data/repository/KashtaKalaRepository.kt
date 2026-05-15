package com.kashtakala.assistant.data.repository

import com.kashtakala.assistant.data.database.KashtaKalaDao
import com.kashtakala.assistant.data.model.PortfolioItem
import com.kashtakala.assistant.data.model.Quotation
import kotlinx.coroutines.flow.Flow

class KashtaKalaRepository(private val dao: KashtaKalaDao) {
    val allQuotations: Flow<List<Quotation>> = dao.getAllQuotations()
    val allPortfolioItems: Flow<List<PortfolioItem>> = dao.getAllPortfolioItems()

    suspend fun addQuotation(quotation: Quotation) {
        dao.insertQuotation(quotation)
    }

    suspend fun addPortfolioItem(item: PortfolioItem) {
        dao.insertPortfolioItem(item)
    }
}
