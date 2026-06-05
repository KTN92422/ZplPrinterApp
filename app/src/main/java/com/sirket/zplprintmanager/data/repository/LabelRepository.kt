package com.sirket.zplprintmanager.data.repository

import android.content.Context
import com.sirket.zplprintmanager.data.model.LabelTemplate

object LabelRepository {
    private var _templates: List<LabelTemplate> = emptyList()
    val templates: List<LabelTemplate>
        get() = _templates

    fun loadLabelsFromAssets(context: Context) {
        try {
            val assetManager = context.assets
            val labelFiles = assetManager.list("labels") ?: emptyArray()

            val loadedTemplates = mutableListOf<LabelTemplate>()
            var id = 1

            // Dosyaları sırayla oku (.pr veya .prn uzantılarını kabul et)
            labelFiles.sorted().forEach { fileName ->
                if (fileName.endsWith(".pr") || fileName.endsWith(".prn")) {
                    try {
                        val inputStream = assetManager.open("labels/$fileName")
                        val zplCode = inputStream.bufferedReader().use { it.readText() }

                        // Dosya adını name olarak kullan (uzantısız)
                        val labelName = fileName.replace(Regex("\\.(pr|prn)$"), "").replace("_", " ")

                        loadedTemplates.add(
                            LabelTemplate(
                                id = id,
                                name = labelName,
                                zplCode = zplCode
                            )
                        )
                        id++
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            _templates = loadedTemplates
        } catch (e: Exception) {
            e.printStackTrace()
            _templates = emptyList()
        }
    }

    fun getLabelById(id: Int): LabelTemplate? = _templates.find { it.id == id }
}