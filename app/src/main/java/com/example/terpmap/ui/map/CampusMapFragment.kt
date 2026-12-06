package com.example.terpmap.ui.map

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.terpmap.R
import com.example.terpmap.model.Coordinates
import com.example.terpmap.model.TerpMapModel
import com.example.terpmap.ui.post.NewPostFragment
import com.example.terpmap.ui.post.PostDetailFragment
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CampusMapFragment : Fragment(R.layout.fragment_campus_map) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val model = ViewModelProvider(requireActivity())[TerpMapModel::class.java]
        val list = view.findViewById<ListView>(R.id.post_list)
        val status = view.findViewById<TextView>(R.id.map_status)

        view.findViewById<Button>(R.id.new_post_button).setOnClickListener {
            // Replace the sample coordinate with a point selected on Google Maps.
            val location = Coordinates(38.9881, -76.9447)
            openScreen(NewPostFragment.newInstance(location))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                model.observePosts().collect {
                    val posts = model.visiblePosts()

                    list.adapter = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_list_item_1,
                        posts.map { it.content.title }
                    )

                    list.setOnItemClickListener { _, _, position, _ ->
                        openScreen(
                            PostDetailFragment.newInstance(
                                posts[position].id
                            )
                        )
                    }

                    status.setText(
                        if (posts.isEmpty()) R.string.no_posts
                        else R.string.sample_map
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                status.setText(R.string.load_posts_failed)
            }
        }
    }

    private fun openScreen(screen: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.terpmap_screen_container, screen)
            .addToBackStack(null)
            .commit()
    }
}
