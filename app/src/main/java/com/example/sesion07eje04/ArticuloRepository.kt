package com.example.sesion07eje04

import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────────────────────────
// EJERCICIO 32 — Patrón Repository
//
// El Repository es la capa intermedia entre la Activity (UI) y el
// DAO (fuente de datos). La Activity solo habla con el Repository;
// nunca toca Room directamente.
//
// Ventajas:
//  - Separación de responsabilidades (SRP)
//  - Fácil de testear: se reemplaza el DAO por un mock
//  - Si se agrega una API REST, solo cambia el Repository
// ─────────────────────────────────────────────────────────────────

class ArticuloRepository(private val dao: ArticuloDao) {

    // Flow reactivo — la UI observa cambios en tiempo real
    val todosLosArticulos: Flow<List<Articulo>> = dao.listarTodos()

    suspend fun insertar(articulo: Articulo): Long = dao.insertar(articulo)

    suspend fun buscarPorCodigo(codigo: Int): Articulo? = dao.buscarPorCodigo(codigo)

    suspend fun actualizar(articulo: Articulo): Int = dao.actualizar(articulo)

    suspend fun eliminarPorCodigo(codigo: Int): Int = dao.eliminarPorCodigo(codigo)
}