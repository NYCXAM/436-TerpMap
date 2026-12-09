package com.example.terpmap.model

import com.google.firebase.database.*
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose

class FirebasePostRepository : PostRepository {

    private val firebase: FirebaseDatabase =
        FirebaseDatabase.getInstance(
            "https://terpmap-77042-default-rtdb.firebaseio.com"
        )

    private val reference: DatabaseReference =
        firebase.getReference("posts")

    private val auth = FirebaseAuth.getInstance()

    private suspend fun authenticate() {
        if (auth.currentUser != null) return

        suspendCancellableCoroutine<Unit> { continuation ->
            auth.signInAnonymously()
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener {
                    continuation.resumeWithException(it)
                }
        }
    }

    override suspend fun createPost(draft: PostDraft): Post {
        authenticate()

        val postReference = reference.push()
        val id = requireNotNull(postReference.key)

        val data = mapOf(
            "title" to draft.title,
            "body" to draft.body,
            "category" to draft.category.name,
            "latitude" to draft.coordinates.latitude,
            "longitude" to draft.coordinates.longitude,
            "eventDate" to draft.eventDate.toString(),
            "priority" to draft.priority.name,
            "authorId" to requireNotNull(auth.currentUser).uid
        )

        return suspendCancellableCoroutine { continuation ->
            postReference.setValue(data)
                .addOnSuccessListener {
                    continuation.resume(Post(id, draft))
                }
                .addOnFailureListener {
                    continuation.resumeWithException(it)
                }
        }
    }

    override suspend fun loadPosts(): List<Post> {
        authenticate()

        return suspendCancellableCoroutine { continuation ->
            val listener = object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        continuation.resume(parsePosts(snapshot))
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    continuation.resumeWithException(
                        error.toException()
                    )
                }
            }

            continuation.invokeOnCancellation {
                reference.removeEventListener(listener)
            }

            reference.addListenerForSingleValueEvent(listener)
        }
    }

    override fun observePosts(): Flow<List<Post>> = callbackFlow {
        authenticate()

        val listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    trySend(parsePosts(snapshot))
                } catch (e: Exception) {
                    close(e)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        reference.addValueEventListener(listener)

        awaitClose {
            reference.removeEventListener(listener)
        }
    }

    private fun parsePosts(snapshot: DataSnapshot): List<Post> {
        val posts = mutableListOf<Post>()

        for (child in snapshot.children) {
            val id = child.key ?: continue

            try {
                val draft = PostDraft(
                    title = child.child("title")
                        .getValue(String::class.java)!!,

                    body = child.child("body")
                        .getValue(String::class.java)!!,

                    category = PostCategory.valueOf(
                        child.child("category")
                            .getValue(String::class.java)!!
                    ),

                    coordinates = Coordinates(
                        child.child("latitude")
                            .getValue(Double::class.java)!!,

                        child.child("longitude")
                            .getValue(Double::class.java)!!
                    ),

                    eventDate = LocalDate.parse(
                        child.child("eventDate")
                            .getValue(String::class.java)!!
                    ),

                    priority = PostPriority.valueOf(
                        child.child("priority")
                            .getValue(String::class.java)!!
                    )
                )

                posts.add(Post(id, draft))

            } catch (e: Exception) {
                android.util.Log.w(
                    "Firebase",
                    "Invalid post: $id",
                    e
                )
            }
        }

        return posts.reversed()
    }
}