package com.stevencorne.gymhelper.utilities

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseModel(
    val id: Int? = null,
    val created_at: String? = null,
    val body_part: String,
    val level: String,
    val min_age: Int,
    val max_age: Int,
    val exercise_text: String
)
