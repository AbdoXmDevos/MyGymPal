package com.abdoxm.mygympal.data.model

data class Exercise(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val targetedBodyParts: List<BodyPart> = emptyList(),
    val typeId: String = ""
)
