package com.example.terpmap.model

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryPostRepository : PostRepository {
    private val posts = mutableListOf(
        Post(
            id = "sample-1",
            content = PostDraft(
                title = "Sidewalk closure",
                body = "Sample post for testing the detail screen.",
                category = PostCategory.CLOSURE,
                coordinates = Coordinates(38.9881, -76.9447),
                eventDate = LocalDate.now(),
                priority = PostPriority.NORMAL,
            ),
        ),
        Post(
            id = "sample-2",
            content = PostDraft(
                title = "Club event",
                body = "Sample post for testing the activity category.",
                category = PostCategory.ACTIVITY,
                coordinates = Coordinates(38.9871, -76.9446),
                eventDate = LocalDate.now(),
                priority = PostPriority.LOW,
            ),
        ),
    )

    private val postUpdates = MutableStateFlow(posts.toList())

    override fun observePosts(): Flow<List<Post>> {
        return postUpdates
    }
    private var nextId = 3

    override suspend fun loadPosts(): List<Post> = posts.toList()

    override suspend fun createPost(draft: PostDraft): Post {
        val post = Post(id = "sample-${nextId++}", content = draft)
        posts.add(0, post)
        postUpdates.value = posts.toList()
        return post
    }
}
