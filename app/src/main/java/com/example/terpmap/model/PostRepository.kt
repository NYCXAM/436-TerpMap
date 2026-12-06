package com.example.terpmap.model

import kotlinx.coroutines.flow.Flow

interface PostRepository {

    suspend fun loadPosts(): List<Post>

    suspend fun createPost(draft: PostDraft): Post

    fun observePosts(): Flow<List<Post>>
}