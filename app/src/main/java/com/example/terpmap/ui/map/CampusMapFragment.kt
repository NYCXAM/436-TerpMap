package com.example.terpmap.ui.map

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.terpmap.R
import com.example.terpmap.model.Coordinates
import com.example.terpmap.model.MapStyle
import com.example.terpmap.model.PostCategory
import com.example.terpmap.model.TerpMapModel
import com.example.terpmap.ui.post.NewPostFragment
import com.example.terpmap.ui.post.PostDetailFragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.button.MaterialButtonToggleGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CampusMapFragment : Fragment(R.layout.fragment_campus_map) {
    private lateinit var model: TerpMapModel
    private lateinit var newPostButton: Button
    private lateinit var status: TextView

    private var map: GoogleMap? = null
    private var lastCamera: CameraPosition? = null
    private var pickingLocation = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        model = ViewModelProvider(requireActivity())[TerpMapModel::class.java]
        newPostButton = view.findViewById(R.id.new_post_button)
        status = view.findViewById(R.id.map_status)
        pickingLocation = savedInstanceState?.getBoolean(PICKING_LOCATION) ?: false

        newPostButton.setOnClickListener {
            pickingLocation = !pickingLocation
            showPickingState()
        }
        showPickingState()

        setUpStyleToggle(view.findViewById(R.id.map_style_toggle))
        setUpCategoryFilter(view.findViewById(R.id.category_filter))

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.campus_map) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            if (this.view != null) onMapReady(googleMap)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(PICKING_LOCATION, pickingLocation)
    }

    override fun onDestroyView() {
        map?.let { lastCamera = it.cameraPosition }
        map = null
        super.onDestroyView()
    }

    private fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        applyMapStyle()
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.moveCamera(
            lastCamera?.let { CameraUpdateFactory.newCameraPosition(it) }
                ?: CameraUpdateFactory.newLatLngZoom(UMD_CENTER, UMD_ZOOM)
        )

        googleMap.setOnMapClickListener { point ->
            if (pickingLocation) {
                pickingLocation = false
                openScreen(
                    NewPostFragment.newInstance(
                        Coordinates(point.latitude, point.longitude)
                    )
                )
            }
        }

        googleMap.setOnMarkerClickListener { marker ->
            val postId = marker.tag as? String ?: return@setOnMarkerClickListener false
            openScreen(PostDetailFragment.newInstance(postId))
            true
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                model.observePosts().collect { showPins() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                android.util.Log.w("CampusMap", "Could not load posts", e)
                status.setText(R.string.load_posts_failed)
            }
        }
    }

    private fun showPins() {
        val googleMap = map ?: return
        val posts = model.visiblePosts()
        googleMap.clear()

        for (post in posts) {
            val draft = post.content
            val marker = googleMap.addMarker(
                MarkerOptions()
                    .position(LatLng(draft.coordinates.latitude, draft.coordinates.longitude))
                    .title(draft.title)
                    .snippet(draft.category.label)
                    .icon(BitmapDescriptorFactory.defaultMarker(pinHue(draft.category)))
            )
            marker?.tag = post.id
        }

        if (!pickingLocation) {
            status.setText(if (posts.isEmpty()) R.string.no_posts else R.string.map_ready)
        }
    }

    private fun showPickingState() {
        newPostButton.setText(if (pickingLocation) R.string.cancel_new_post else R.string.new_post)
        status.setText(if (pickingLocation) R.string.pick_location_prompt else R.string.map_ready)
    }

    private fun setUpStyleToggle(toggle: MaterialButtonToggleGroup) {
        toggle.check(
            if (model.mapStyle == MapStyle.SATELLITE) R.id.map_style_satellite
            else R.id.map_style_standard
        )
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            model.mapStyle =
                if (checkedId == R.id.map_style_satellite) MapStyle.SATELLITE
                else MapStyle.STANDARD
            applyMapStyle()
        }
    }

    private fun applyMapStyle() {
        map?.mapType =
            if (model.mapStyle == MapStyle.SATELLITE) GoogleMap.MAP_TYPE_SATELLITE
            else GoogleMap.MAP_TYPE_NORMAL
    }

    private fun setUpCategoryFilter(spinner: Spinner) {
        // Position 0 is "All", which the model stores as a null filter.
        val options = listOf<PostCategory?>(null) + PostCategory.entries
        val labels = options.map { it?.label ?: getString(R.string.category_all) }

        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            labels
        )
        spinner.setSelection(options.indexOf(model.categoryFilter), false)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                val selected = options[position]
                if (selected != model.categoryFilter) {
                    model.categoryFilter = selected
                    showPins()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun pinHue(category: PostCategory): Float = when (category) {
        PostCategory.TRAFFIC -> BitmapDescriptorFactory.HUE_ORANGE
        PostCategory.HAZARD -> BitmapDescriptorFactory.HUE_RED
        PostCategory.CLOSURE -> BitmapDescriptorFactory.HUE_VIOLET
        PostCategory.ACTIVITY -> BitmapDescriptorFactory.HUE_AZURE
    }

    private fun openScreen(screen: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.terpmap_screen_container, screen)
            .addToBackStack(null)
            .commit()
    }

    private companion object {
        const val PICKING_LOCATION = "picking_location"
        val UMD_CENTER = LatLng(38.9869, -76.9426)
        const val UMD_ZOOM = 15.5f
    }
}
