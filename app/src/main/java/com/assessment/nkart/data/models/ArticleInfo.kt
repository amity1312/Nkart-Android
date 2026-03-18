package com.assessment.nkart.data.models

data class ArticleInfo(
    val userId : Int,
    val id: Int,
    val title: String="",
    val completed :Boolean = false
)
