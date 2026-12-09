package com.example.ternakku.repositori

import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.network.ServiceApiTernak
import com.example.ternakku.network.TokenManager

interface RepositoryHewan {
    suspend fun getAllHewan(search: String? = null, status: String? = null): Result<List<DataHewan>>
    suspend fun getHewanById(id: Int): Result<DataHewan>
    suspend fun createHewan(request: HewanRequest): Result<DataHewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<DataHewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class JaringanRepositoryHewan(
    private val serviceApi: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryHewan {

    private fun <T> handleAuthFailure(code: Int, message: String): Result<T> {
        return if (code == 401 || code == 403) {
            tokenManager.clearAuthData()
            Result.failure(UnauthorizedException(message))
        } else {
            Result.failure(Exception(message))
        }
    }

    override suspend fun getAllHewan(
        search: String?,
        status: String?
    ): Result<List<DataHewan>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotBlank() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotBlank() }
            val response = serviceApi.getAllHewan(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful) {
                val rawList = response.body()?.data ?: emptyList()
                // Filter di sisi client juga agar Search & Status tetap jalan meski backend belum memfilter query
                val filtered = rawList.filter { hewan ->
                    val matchSearch = cleanSearch == null ||
                        hewan.nama.contains(cleanSearch, ignoreCase = true) ||
                        hewan.jenis.contains(cleanSearch, ignoreCase = true)
                    val matchStatus = cleanStatus == null ||
                        hewan.status.equals(cleanStatus, ignoreCase = true)
                    matchSearch && matchStatus
                }
                Result.success(filtered)
            } else {
                handleAuthFailure(response.code(), ErrorParser.parse(response))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override suspend fun getHewanById(id: Int): Result<DataHewan> {
        return try {
            val response = serviceApi.getHewanById(id)
            if (response.isSuccessful) {
                val data = response.body()?.data
                    ?: return Result.failure(Exception("Data hewan tidak ditemukan"))
                Result.success(data)
            } else {
                handleAuthFailure(response.code(), ErrorParser.parse(response))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Result<DataHewan> {
        return try {
            val response = serviceApi.createHewan(request)
            if (response.isSuccessful) {
                val data = response.body()?.data
                    ?: return Result.failure(Exception("Respon server tidak lengkap"))
                Result.success(data)
            } else {
                handleAuthFailure(response.code(), ErrorParser.parse(response))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan data: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<DataHewan> {
        return try {
            val response = serviceApi.updateHewan(id, request)
            if (response.isSuccessful) {
                val data = response.body()?.data
                    ?: return Result.failure(Exception("Respon server tidak lengkap"))
                Result.success(data)
            } else {
                handleAuthFailure(response.code(), ErrorParser.parse(response))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = serviceApi.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data hewan berhasil dihapus")
            } else {
                handleAuthFailure(response.code(), ErrorParser.parse(response))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }
}
