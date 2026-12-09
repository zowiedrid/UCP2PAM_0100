package com.example.ternakku.repositori

import com.example.ternakku.modeldata.ApiErrorResponse
import kotlinx.serialization.json.Json
import retrofit2.Response

class UnauthorizedException(
    message: String = "Sesi telah berakhir, silakan login kembali",
) : Exception(message)

object ErrorParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(response: Response<*>): String {
        val errorBodyString = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (!errorBodyString.isNullOrBlank()) {
            try {
                val apiError = json.decodeFromString<ApiErrorResponse>(errorBodyString)

                val errorsFormatted = apiError.errors
                    ?.asSequence()
                    ?.map { it.msg }
                    ?.filter { it.isNotBlank() }
                    ?.joinToString("\n")

                val extractedMessage = when {
                    !apiError.message.isNullOrBlank() -> apiError.message
                    !errorsFormatted.isNullOrBlank() -> errorsFormatted
                    else -> null
                }

                if (!extractedMessage.isNullOrBlank()) {
                    return extractedMessage
                }
            } catch (_: Exception) {
                // Parsing JSON gagal, gunakan pesan fallback berdasarkan status code
            }
        }

        return getFallbackMessage(response.code())
    }

    fun getFallbackMessage(statusCode: Int): String {
        return when (statusCode) {
            401 -> "Sesi telah berakhir, silakan login kembali"
            403 -> "Anda tidak memiliki akses ke sumber daya ini"
            404 -> "Data tidak ditemukan"
            else -> "Terjadi kesalahan pada server (HTTP $statusCode)"
        }
    }
}
