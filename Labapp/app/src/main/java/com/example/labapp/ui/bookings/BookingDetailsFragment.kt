package com.example.labapp.ui.bookings

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.domain.model.Booking
import com.example.labapp.ui.cars.showCarSummary
import com.example.labapp.ui.formatLong
import com.example.labapp.ui.home.FullScreenFragment
import kotlinx.coroutines.launch

class BookingDetailsFragment : Fragment(R.layout.booking_details_screen), FullScreenFragment {

    private val viewModel: BookingDetailsViewModel by viewModels { BookingDetailsViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }
        view.findViewById<View>(R.id.booking_cancel_button).setOnClickListener { viewModel.onCancelClick() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.booking.collect { booking -> booking?.let { showBooking(view, it) } } }
                launch { viewModel.cancelled.collect { parentFragmentManager.popBackStack() } }
            }
        }
    }

    private fun showBooking(view: View, booking: Booking) {
        val cost = booking.cost
        val days = resources.getQuantityString(R.plurals.days_count, cost.days, cost.days)

        view.findViewById<TextView>(R.id.toolbar_title).text = getString(R.string.booking_details_title, booking.number)
        showCarSummary(view, booking.car)
        view.findViewById<TextView>(R.id.booking_address_value).text = booking.car.address
        view.findViewById<TextView>(R.id.booking_start_value).text =
            getString(R.string.rental_time_date, booking.startDate.formatLong())
        view.findViewById<TextView>(R.id.booking_end_value).text =
            getString(R.string.rental_time_date, booking.endDate.formatLong())
        view.findViewById<TextView>(R.id.booking_driver_value).text = booking.driverName
        view.findViewById<TextView>(R.id.booking_license_value).text = booking.licenseNumber
        view.findViewById<TextView>(R.id.booking_status_value).setText(
            if (booking.isActive()) R.string.booking_status_approved else R.string.booking_status_finished
        )
        view.findViewById<TextView>(R.id.booking_rent_days).text = days
        view.findViewById<TextView>(R.id.booking_rent_value).text = getString(R.string.money, cost.rentTotal)
        view.findViewById<TextView>(R.id.booking_insurance_days).text = days
        view.findViewById<TextView>(R.id.booking_insurance_value).text = getString(R.string.money, cost.insuranceTotal)
        view.findViewById<TextView>(R.id.booking_total_value).text = getString(R.string.money, cost.total)
        view.findViewById<View>(R.id.booking_cancel_button).visibility =
            if (booking.isActive()) View.VISIBLE else View.GONE
    }

    companion object {
        const val ARG_BOOKING_ID = "booking_id"

        fun newInstance(bookingId: Long) = BookingDetailsFragment().apply {
            arguments = bundleOf(ARG_BOOKING_ID to bookingId)
        }
    }
}
