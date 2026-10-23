package com.example.labapp.ui.bookings

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity
import kotlinx.coroutines.launch

class MyBookingsFragment : Fragment(R.layout.my_bookings_screen), FullScreenFragment {

    private val viewModel: MyBookingsViewModel by viewModels { MyBookingsViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.bookings_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        val adapter = BookingAdapter { booking ->
            (requireActivity() as HomeActivity).openScreen(BookingDetailsFragment.newInstance(booking.id))
        }
        val list = view.findViewById<RecyclerView>(R.id.bookings_list)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter
        val emptyText = view.findViewById<View>(R.id.bookings_empty)

        viewModel.loadBookings()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.bookings.collect { bookings ->
                    if (bookings == null) return@collect
                    adapter.submitList(bookings)
                    emptyText.visibility = if (bookings.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
