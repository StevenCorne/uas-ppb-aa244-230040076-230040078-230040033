package com.stevencorne.gymhelper.utilities

import android.content.Context
import android.util.Log
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface AuthResponse{
    data object  Success: AuthResponse
    data class Error (val Message:String?): AuthResponse
}

class AuthManager(
    private val context: Context
){
    private val supabase = createSupabaseClient(
        supabaseUrl = "https://tfzthfknogudmuzwoluz.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRmenRoZmtub2d1ZG11endvbHV6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkyNTUwNzAsImV4cCI6MjA5NDgzMTA3MH0.MHfaTGV8kmECTdbH5hM544igfjRKtSXlwJGq6DyVHCI"
    ) {
        install(Auth)
        install(io.github.jan.supabase.postgrest.Postgrest)
    }

    fun signUpUserWithEmail(
        emailValue: String,
        passwordValue: String,
        profileData: Profile
    ): Flow<AuthResponse> = flow {
        try {
            val user = supabase.auth.signUpWith(Email) {
                email = emailValue
                password = passwordValue
                data = buildJsonObject {
                    put("full_name", profileData.nama_lengkap)
                    put("nick_name", profileData.nama_panggilan)
                    put("phone_number", profileData.nomor_telepon)
                    put("birthday", profileData.tanggal_lahir)
                    put("gender", profileData.jenis_kelamin)
                    put("height", profileData.tinggi_badan)
                    put("weight", profileData.berat_badan)
                }
            }

            emit(AuthResponse.Success)
        } catch (e: Exception) {
            emit(AuthResponse.Error(e.localizedMessage ?: "Gagal mendaftar"))
        }
    }

    fun signInUserWithEmail(emailValue: String, passwordValue: String): Flow<AuthResponse> = flow {
        try {
            supabase.auth.signInWith(Email) {
                email = emailValue
                password = passwordValue
            }
            emit(AuthResponse.Success)
        } catch (e: Exception) {
            emit(AuthResponse.Error(e.localizedMessage))
        }
    }
    fun getCurrentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }
    fun getCurrentUserEmail(): String? {
        return supabase.auth.currentUserOrNull()?.email
    }

    suspend fun insertProfile(profile: Profile) {
        supabase.from("profiles").insert(profile)
    }

    suspend fun getUserProfile(): Profile? {
        val userId = getCurrentUserId() ?: return null

        return try {
            supabase.from("profiles")
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingleOrNull<Profile>()
        } catch (e: Exception) {
            Log.e("GetProfileError", e.localizedMessage ?: "Gagal mengambil data profil")
            null
        }
    }


}