package com.example.a4_1.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.a4_1.R
import com.example.a4_1.viewmodel.EventViewModel
import com.google.android.material.snackbar.Snackbar

class EventListFragment : Fragment(R.layout.fragment_event_list) {
    private val eventViewModel: EventViewModel by activityViewModels()
    private lateinit var eventAdapter: EventAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_events)
        val emptyText = view.findViewById<TextView>(R.id.text_empty_events)

        eventAdapter = EventAdapter(
            onEditClick = { event ->
                val args = Bundle().apply {
                    putInt("eventId", event.id)
                }
                findNavController().navigate(
                    R.id.action_eventListFragment_to_addEditEventFragment,
                    args
                )
            },
            onDeleteClick = { event ->
                eventViewModel.deleteEvent(event)
                Snackbar.make(view, "Event deleted successfully", Snackbar.LENGTH_SHORT).show()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = eventAdapter

        eventViewModel.allEvents.observe(viewLifecycleOwner) { events ->
            eventAdapter.submitList(events)
            emptyText.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (events.isEmpty()) View.GONE else View.VISIBLE
        }
    }
}
