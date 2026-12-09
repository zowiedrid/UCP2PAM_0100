package com.example.ternakku.repositori

import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import com.example.ternakku.network.ServiceApiTernak
import com.example.ternakku.network.TokenManager

interface RepositoryAuth {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    fun isLoggedIn(): Boolean
    fun getUsername(): String
    fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = serviceApi.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respon server kosong"))
                tokenManager.saveAuthData(
                    token = body.token,
                    username = body.user?.username ?: email.trim()
                )
                Result.success(body)
            } else {
                Result.failure(Exception(ErrorParser.parse(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = serviceApi.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(Exception("Respon server kosong"))
                Result.success(body)
            } else {
                Result.failure(Exception(ErrorParser.parse(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    override fun getUsername(): String = tokenManager.getUsername() ?: ""

    override fun logout() {
        tokenManager.clearAuthData()
    }
}
