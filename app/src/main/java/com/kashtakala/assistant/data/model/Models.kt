package com.kashtakala.assistant.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotations")
data class Quotation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val length: Double,
    val width: Double,
    val height: Double,
    val woodType: String,
    val laborCost: Double,
    val materialCost: Double,
    val totalPrice: Double,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "portfolio_items")
data class PortfolioItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val customerName: String,
    val cost: Double,
    val completionDate: String,
    val imageUrl: String,
    val notes: String
)

data class FurnitureDesign(
    val id: String,
    val name: String,
    val category: String,
    val imageUrl: String,
    val woodNeeded: String,
    val estimatedCost: Double,
    val rating: Float,
    val isFavorite: Boolean = false
)
