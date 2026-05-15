package com.kashtakala.assistant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.kashtakala.assistant.data.database.KashtaKalaDatabase
import com.kashtakala.assistant.data.model.PortfolioItem
import com.kashtakala.assistant.data.model.Quotation
import com.kashtakala.assistant.data.repository.KashtaKalaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        KashtaKalaDatabase::class.java,
        "kashtakala_db"
    ).build()
    
    private val repository = KashtaKalaRepository(db.dao())
    
    val quotations: Flow<List<Quotation>> = repository.allQuotations
    val portfolioItems: Flow<List<PortfolioItem>> = repository.allPortfolioItems

    fun addQuotation(quotation: Quotation) {
        viewModelScope.launch {
            repository.addQuotation(quotation)
        }
    }

    fun addPortfolioItem(item: PortfolioItem) {
        viewModelScope.launch {
            repository.addPortfolioItem(item)
        }
    }
}
