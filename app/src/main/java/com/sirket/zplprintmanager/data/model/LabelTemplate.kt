package com.sirket.zplprintmanager.data.model

data class LabelTemplate(
    val id: Int,
    val name: String,
    val zplCode: String,
    val description: String = ""
)