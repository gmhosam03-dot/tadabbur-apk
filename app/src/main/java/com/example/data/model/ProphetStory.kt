package com.example.data.model

data class ProphetStorySection(
    val heading: String,
    val body: String
)

data class ProphetStory(
    val order: Int,
    val id: String,
    val name: String,
    val shortName: String,
    val title: String,
    val summary: String,
    val surahs: String,
    val sections: List<ProphetStorySection>,
    val lessons: List<String>
)
