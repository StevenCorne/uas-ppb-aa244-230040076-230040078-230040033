package com.stevencorne.gymhelper.utilities

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val nama_lengkap: String,
    val nama_panggilan: String,
    val nomor_telepon: String,
    val tanggal_lahir: String,
    val jenis_kelamin: String,
    val tinggi_badan: Int,
    val berat_badan: Int,
    val foto_profil_url: String? = null
)