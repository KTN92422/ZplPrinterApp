package com.sirket.zplprintmanager.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "printers")
data class Printer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val macAddress: String,
    val name: String,
    val displayName: String? = null, // Kullanıcı tarafından düzenlenen ad
    val lastUsedAt: Long? = null
)