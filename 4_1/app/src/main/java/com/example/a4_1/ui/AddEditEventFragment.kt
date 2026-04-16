package com.example.a4_1.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.a4_1.R
import com.example.a4_1.data.Event
import com.example.a4_1.viewmodel.EventViewModel
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddEditEventFragment : Fragment(R.layout.fragment_add_edit_event) {
    private val eventViewModel: EventViewModel by activityViewModels()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private var editingEventId: Int = -1
    private var selectedDateTime: Calendar? = null

    private lateinit var titleEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var locationEditText: EditText
    private lateinit var dateButton: Button
    private lateinit var timeButton: Button
    private lateinit var saveButton: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        titleEditText = view.findViewById(R.id.edit_title)
        categorySpinner = view.findViewById(R.id.spinner_category)
        locationEditText = view.findViewById(R.id.edit_location)
        dateButton = view.findViewById(R.id.button_pick_date)
        timeButton = view.findViewById(R.id.button_pick_time)
        saveButton = view.findViewById(R.id.button_save_event)

        setupCategorySpinner()

        editingEventId = arguments?.getInt("eventId", -1) ?: -1
        if (editingEventId != -1) {
            saveButton.text = getString(R.string.update_event)
            prefillEventDetails()
        }

        dateButton.setOnClickListener { showDatePicker() }
        timeButton.setOnClickListener { showTimePicker() }
        saveButton.setOnClickListener { saveEvent(view) }
    }

    private fun setupCategorySpinner() {
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.event_categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter
        }
    }

    private fun prefillEventDetails() {
        eventViewModel.allEvents.observe(viewLifecycleOwner) { events ->
            val event = events.firstOrNull { it.id == editingEventId } ?: return@observe
            titleEditText.setText(event.title)
            locationEditText.setText(event.location)

            val categories = resources.getStringArray(R.array.event_categories)
            val categoryIndex = categories.indexOf(event.category)
            if (categoryIndex >= 0) {
                categorySpinner.setSelection(categoryIndex)
            }

            selectedDateTime = Calendar.getInstance().apply {
                timeInMillis = event.eventDateTime
            }
            updateDateTimeButtons()
        }
    }

    private fun showDatePicker() {
        val calendar = selectedDateTime ?: Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val updated = selectedDateTime ?: Calendar.getInstance()
                updated.set(Calendar.YEAR, year)
                updated.set(Calendar.MONTH, month)
                updated.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                selectedDateTime = updated
                updateDateTimeButtons()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }

    private fun showTimePicker() {
        val calendar = selectedDateTime ?: Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val updated = selectedDateTime ?: Calendar.getInstance()
                updated.set(Calendar.HOUR_OF_DAY, hourOfDay)
                updated.set(Calendar.MINUTE, minute)
                updated.set(Calendar.SECOND, 0)
                updated.set(Calendar.MILLISECOND, 0)
                selectedDateTime = updated
                updateDateTimeButtons()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeButtons() {
        val millis = selectedDateTime?.timeInMillis ?: return
        dateButton.text = dateFormat.format(Date(millis))
        timeButton.text = timeFormat.format(Date(millis))
    }

    private fun saveEvent(rootView: View) {
        val title = titleEditText.text.toString().trim()
        val category = categorySpinner.selectedItem.toString()
        val location = locationEditText.text.toString().trim()
        val eventMillis = selectedDateTime?.timeInMillis

        when {
            title.isBlank() -> {
                Snackbar.make(rootView, "Title is required", Snackbar.LENGTH_SHORT).show()
                return
            }
            eventMillis == null -> {
                Snackbar.make(rootView, "Date is required", Snackbar.LENGTH_SHORT).show()
                return
            }
            editingEventId == -1 && eventMillis < System.currentTimeMillis() -> {
                Snackbar.make(rootView, "Past dates are not allowed", Snackbar.LENGTH_SHORT).show()
                return
            }
        }

        val event = Event(
            id = if (editingEventId == -1) 0 else editingEventId,
            title = title,
            category = category,
            location = location,
            eventDateTime = eventMillis
        )

        if (editingEventId == -1) {
            eventViewModel.insertEvent(event)
            Toast.makeText(requireContext(), "Event saved successfully", Toast.LENGTH_SHORT).show()
        } else {
            eventViewModel.updateEvent(event)
            Toast.makeText(requireContext(), "Event updated successfully", Toast.LENGTH_SHORT).show()
        }

        findNavController().navigate(R.id.eventListFragment)
    }
}
