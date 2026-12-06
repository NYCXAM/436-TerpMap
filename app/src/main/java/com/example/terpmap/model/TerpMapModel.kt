package com.example.terpmap.model

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

class TerpMapModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: PostRepository =
        FirebasePostRepository()

    private val preferences =
        application.getSharedPreferences(
            "terpmap_settings",
            Context.MODE_PRIVATE
        )

    private var posts = emptyList<Post>()

    var mapStyle: MapStyle
        get() = MapStyle.entries.firstOrNull {
            it.name == preferences.getString("map_style", null)
        } ?: MapStyle.STANDARD

        set(value) = preferences.edit()
            .putString("map_style", value.name)
            .apply()

    var categoryFilter: PostCategory?
        get() = PostCategory.entries.firstOrNull {
            it.name == preferences.getString("category_filter", null)
        }

        set(value) = preferences.edit()
            .putString("category_filter", value?.name)
            .apply()

    suspend fun refreshPosts() {
        posts = repository.loadPosts()
    }

    fun observePosts(): Flow<List<Post>> {
        return repository.observePosts().onEach {
            posts = it
        }
    }

    fun visiblePosts(): List<Post> {
        val category = categoryFilter

        return if (category == null) posts
        else posts.filter {
            it.content.category == category
        }
    }

    fun findPost(postId: String): Post? {
        return posts.firstOrNull {
            it.id == postId
        }
    }

    suspend fun publish(draft: PostDraft): Post {
        require(
            draft.title.isNotBlank() &&
                    draft.body.isNotBlank()
        )

        val post = repository.createPost(draft)

        posts = listOf(post) + posts.filterNot {
            it.id == post.id
        }

        if (
            categoryFilter != null &&
            categoryFilter != post.content.category
        ) {
            categoryFilter = null
        }

        return post
    }
}