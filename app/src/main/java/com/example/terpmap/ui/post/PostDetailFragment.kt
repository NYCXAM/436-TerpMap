package com.example.terpmap.ui.post

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.terpmap.R
import com.example.terpmap.model.TerpMapModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PostDetailFragment : Fragment(R.layout.fragment_post_detail) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val model = ViewModelProvider(requireActivity())[TerpMapModel::class.java]
        val postId = requireNotNull(requireArguments().getString(POST_ID))
        val title = view.findViewById<TextView>(R.id.detail_title)
        val body = view.findViewById<TextView>(R.id.detail_body)
        val metadata = view.findViewById<TextView>(R.id.detail_metadata)
        view.findViewById<Button>(R.id.back_button).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (model.findPost(postId) == null) model.refreshPosts()
                val post = model.findPost(postId)
                if (post == null) {
                    title.setText(R.string.post_not_found)
                    return@launch
                }

                val content = post.content
                title.text = content.title
                body.text = content.body
                metadata.text = getString(
                    R.string.post_metadata_format,
                    content.category.label,
                    content.eventDate.toString(),
                    content.priority.name,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                title.setText(R.string.load_posts_failed)
            }
        }
    }

    companion object {
        private const val POST_ID = "postId"

        fun newInstance(postId: String) = PostDetailFragment().apply {
            arguments = bundleOf(POST_ID to postId)
        }
    }
}
