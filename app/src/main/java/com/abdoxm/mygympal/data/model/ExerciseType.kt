package com.abdoxm.mygympal.data.model

data class ExerciseType(
    val id: String = "",
    val name: String = "",
    val bodyParts: List<BodyPart> = emptyList(),
    val iconUrl: String? = null
)
