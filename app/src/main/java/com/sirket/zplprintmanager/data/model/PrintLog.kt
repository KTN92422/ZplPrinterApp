package com.sirket.zplprintmanager.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "print_logs")
data class PrintLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val printerId: Int,
    val labelTemplateId: Int,
    val labelName: String,
    val status: String, // "SUCCESS" veya "FAILED"
    val errorMessage: String? = null,
    val timestamp: Long
)