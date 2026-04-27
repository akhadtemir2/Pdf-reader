package com.sagyndyk.pdfreader.model

data class RecentDocument(
    val id: String,
    val title: String,
    val lastPage: Int,
    val totalPages: Int,
)
