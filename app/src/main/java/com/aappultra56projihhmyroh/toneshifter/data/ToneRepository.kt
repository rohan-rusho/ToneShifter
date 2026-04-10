package com.aappultra56projihhmyroh.toneshifter.data

import android.util.Log
import com.aappultra56projihhmyroh.toneshifter.BuildConfig
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftDao
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftEntity
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow

class ToneRepository(private val toneShiftDao: ToneShiftDao) {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-flash-latest",
        apiKey = "AIzaSyCGeXim0t7FmqIocwwKuzjcvb4D1Tuaz7o"
    )

    val allHistory: Flow<List<ToneShiftEntity>> = toneShiftDao.getAllHistory()
    val savedShifts: Flow<List<ToneShiftEntity>> = toneShiftDao.getSavedShifts()

    suspend fun rewriteText(text: String, tones: List<String>): String? {

        val prompt = """
            Rewrite the following text using these tones: ${tones.joinToString(", ")}.
            Keep the original meaning unchanged.
            Improve clarity and readability.

            Text:
            $text
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(
                content {
                    text(prompt) // ✅ CORRECT FORMAT
                }
            )

            val rewrittenText = response.text

            if (rewrittenText.isNullOrBlank()) {
                Log.e("ToneRepository", "Empty response from Gemini: $response")
                return null
            }

            rewrittenText

        } catch (e: Exception) {
            Log.e("ToneRepository", "Error generating content", e)
            null
        }
    }

    suspend fun insert(toneShift: ToneShiftEntity) {
        toneShiftDao.insert(toneShift)
    }

    suspend fun update(toneShift: ToneShiftEntity) {
        toneShiftDao.update(toneShift)
    }

    suspend fun delete(toneShift: ToneShiftEntity) {
        toneShiftDao.delete(toneShift)
    }

    suspend fun clearHistory() {
        toneShiftDao.clearHistory()
    }

    suspend fun deleteAllData() {
        toneShiftDao.deleteAllData()
    }
}