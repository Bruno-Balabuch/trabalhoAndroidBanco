package com.example.receitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "receitas")
@TypeConverters(Converters::class)
data class Receita(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val time: String,
    val difficulty: String,
    val rating: String,
    val imageRes: Int,
    val category: String,
    val ingredientes: List<String>,
    val preparo: List<String>
)
