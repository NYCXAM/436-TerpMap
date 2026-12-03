package com.example.terpmap.model

interface PostRepository {
    suspend fun loadPosts(): List<Post>

    // Return the saved post with its repository-assigned ID.
    suspend fun createPost(draft: PostDraft): Post
}
