package com.stevencorne.gymhelper.utilities

import android.content.Context
import android.net.Uri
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
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage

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
        install(Storage)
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

    fun updateProfile(profile: Profile): Flow<AuthResponse> = flow {
        try {
            supabase.from("profiles").update(profile) {
                filter {
                    eq("id", profile.id)
                }
            }
            emit(AuthResponse.Success)
        } catch (e: Exception) {
            emit(AuthResponse.Error(e.localizedMessage ?: "Gagal memperbarui profil"))
        }
    }


    suspend fun uploadProfileImage(imageUri: Uri): String? {
        return try {
            val userId = getCurrentUserId() ?: throw Exception("User belum login")

            val imageBytes = context.contentResolver.openInputStream(imageUri)?.use { inputStream ->
                inputStream.readBytes()
            } ?: throw Exception("Gagal membaca file gambar")

            val fileName = "$userId-profile.jpg"

            val bucket = supabase.storage.from("FotoProfil")

            bucket.upload(path = fileName, data = imageBytes) {
                upsert = true
            }

            val timestamp = System.currentTimeMillis()
            val publicUrl = bucket.publicUrl(fileName) + "?t=$timestamp"

            publicUrl
        } catch (e: Exception) {
            Log.e("UploadImageError", e.localizedMessage ?: "Gagal upload gambar ke Supabase")
            null
        }
    }


    suspend fun getExercisesByAgeAndPart(bodyPart: String, age: Int): List<ExerciseModel> {
        return try {
            supabase.from("exercises")
                .select {
                    filter {
                        eq("body_part", bodyPart)
                        lte("min_age", age)
                        gte("max_age", age)
                    }
                }
                .decodeList<ExerciseModel>()
        } catch (e: Exception) {
            Log.e("GetExercisesError", e.localizedMessage ?: "Gagal")

            // KITA MUNCULKAN ERRORNYA LANGSUNG KE LAYAR HP AGAR KETAHUAN PENYAKITNYA!
            listOf(
                ExerciseModel(
                    body_part = bodyPart,
                    level = "Beginner",
                    min_age = 0,
                    max_age = 99,
                    exercise_text = "ERROR SUPABASE: ${e.message}"
                ),
                ExerciseModel(
                    body_part = bodyPart,
                    level = "Intermediate",
                    min_age = 0,
                    max_age = 99,
                    exercise_text = "ERROR SUPABASE: ${e.message}"
                ),
                ExerciseModel(
                    body_part = bodyPart,
                    level = "Pro",
                    min_age = 0,
                    max_age = 99,
                    exercise_text = "ERROR SUPABASE: ${e.message}"
                )
            )
        }
    }
}

