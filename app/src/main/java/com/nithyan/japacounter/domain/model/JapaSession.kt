package com.nithyan.japacounter.domain.model

data class JapaSession(
    val id: Long = 0,
    val mantraId: Long,
    val startTime: Long,
    val endTime: Long,
    val repetitionCount: Int,
    val malaCount: Int,
    val duration: Long
)
