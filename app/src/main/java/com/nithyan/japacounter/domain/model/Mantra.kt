package com.nithyan.japacounter.domain.model

data class Mantra(
    val id: Long = 0,
    val name: String,
    val text: String,
    val targetCount: Int,
    val malaSize: Int = 108,
    val isFavorite: Boolean = false,
    val audioFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
