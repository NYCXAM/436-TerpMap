package com.example.terpmap.ui.post

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.terpmap.R
import com.example.terpmap.model.Coordinates
import com.example.terpmap.model.PostCategory
import com.example.terpmap.model.PostDraft
import com.example.terpmap.model.PostPriority
import com.example.terpmap.model.TerpMapModel
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import android.widget.RadioButton
import android.widget.CalendarView
import android.widget.SeekBar
import java.util.Calendar

class NewPostFragment : Fragment(R.layout.fragment_new_post) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val model = ViewModelProvider(requireActivity())[TerpMapModel::class.java]
        val args = requireArguments()
        val location = Coordinates(args.getDouble(LATITUDE), args.getDouble(LONGITUDE))
        val title = view.findViewById<EditText>(R.id.post_title_input)
        val body = view.findViewById<EditText>(R.id.post_body_input)
        val status = view.findViewById<TextView>(R.id.publish_status)
        val publish = view.findViewById<Button>(R.id.publish_button)

        val rbTraffic = view.findViewById<RadioButton>(R.id.category_traffic)
        val rbHazard = view.findViewById<RadioButton>(R.id.category_hazard)
        val rbClosure = view.findViewById<RadioButton>(R.id.category_closure)
        val rbActivity = view.findViewById<RadioButton>(R.id.category_activity)

        rbActivity.isChecked = true

        val calendar = view.findViewById<CalendarView>(R.id.event_calendar)
        val previousDate = selectedCalendarDate

        if (previousDate != null) {
            calendar.date = previousDate
        }

        calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = LocalDate.of(year, month + 1, dayOfMonth)

            val pickedDate = Calendar.getInstance()
            pickedDate.set(year, month, dayOfMonth)
            selectedCalendarDate = pickedDate.timeInMillis
        }

        val prioritySlider = view.findViewById<SeekBar>(R.id.priority_slider)
        val priorityLabel = view.findViewById<TextView>(R.id.priority_label)

        var selectedPriority = PostPriority.NORMAL

        prioritySlider.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (progress == 0) {
                    selectedPriority = PostPriority.LOW
                    priorityLabel.setText(R.string.priority_low)
                } else if (progress == 1) {
                    selectedPriority = PostPriority.NORMAL
                    priorityLabel.setText(R.string.priority_normal)
                } else {
                    selectedPriority = PostPriority.HIGH
                    priorityLabel.setText(R.string.priority_high)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        view.findViewById<TextView>(R.id.selected_location).text =
            getString(R.string.selected_location_format, location.latitude, location.longitude)

        view.findViewById<Button>(R.id.back_button).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        publish.setOnClickListener {
            val postTitle = title.text.toString().trim()
            val postBody = body.text.toString().trim()
            if (postTitle.isBlank() || postBody.isBlank()) {
                status.setText(R.string.post_fields_required)
                return@setOnClickListener
            }

            var category = PostCategory.ACTIVITY

            if (rbTraffic.isChecked) {
                category = PostCategory.TRAFFIC
            } else if (rbHazard.isChecked) {
                category = PostCategory.HAZARD
            } else if (rbClosure.isChecked) {
                category = PostCategory.CLOSURE
            }

            val draft = PostDraft(
                title = postTitle,
                body = postBody,
                category = category,
                coordinates = location,
                eventDate = selectedDate,
                priority = selectedPriority,
            )
            publish.isEnabled = false
            status.text = ""
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    model.publish(draft)
                    parentFragmentManager.popBackStack()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    status.setText(R.string.publish_failed)
                    publish.isEnabled = true
                }
            }
        }
    }

    companion object {
        private const val LATITUDE = "latitude"
        private const val LONGITUDE = "longitude"

        private var selectedDate = LocalDate.now()
        private var selectedCalendarDate: Long? = null

        fun newInstance(location: Coordinates) = NewPostFragment().apply {
            selectedDate = LocalDate.now()
            selectedCalendarDate = null

            arguments = bundleOf(LATITUDE to location.latitude, LONGITUDE to location.longitude)
        }
    }
}
