package com.example.receitas

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ReceitaDAO {
    @Insert
    suspend fun inserir(receita: Receita)

    @Query("SELECT * FROM receitas")
    suspend fun buscarTodos(): List<Receita>

    @Query("SELECT * FROM receitas WHERE category = :categoria")
    suspend fun buscarPorCategoria(categoria: String): List<Receita>
}
