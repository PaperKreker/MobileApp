package com.example.labapp.ui.rental

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.util.Pair
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.ui.cars.showCarSummary
import com.example.labapp.ui.formatLong
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class RentalFragment : Fragment(R.layout.rental_screen), FullScreenFragment {

    private val viewModel: RentalViewModel by viewModels { RentalViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.rental_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }
        view.findViewById<View>(R.id.rental_dates).setOnClickListener { showDatePicker() }
        view.findViewById<View>(R.id.rental_continue_button).setOnClickListener { viewModel.onContinueClick() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(view, it) } }
                launch {
                    viewModel.bookingCreated.collect {
                        (requireActivity() as HomeActivity).openScreenWithoutBack(BookingSuccessFragment())
                    }
                }
                launch {
                    viewModel.bookingError.collect {
                        Toast.makeText(requireContext(), R.string.error_booking, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun render(view: View, state: RentalUiState) {
        view.findViewById<View>(R.id.rental_progress).visibility =
            if (state is RentalUiState.Loading) View.VISIBLE else View.GONE
        view.findViewById<View>(R.id.rental_error).visibility =
            if (state is RentalUiState.Error) View.VISIBLE else View.GONE

        val isContent = state is RentalUiState.Content
        view.findViewById<View>(R.id.rental_content).visibility = if (isContent) View.VISIBLE else View.GONE
        view.findViewById<View>(R.id.rental_continue_button).visibility = if (isContent) View.VISIBLE else View.GONE
        if (state !is RentalUiState.Content) return

        val cost = state.cost
        val days = resources.getQuantityString(R.plurals.days_count, cost.days, cost.days)

        showCarSummary(view, state.car)
        view.findViewById<TextView>(R.id.rental_start_value).text =
            getString(R.string.rental_time_date, state.startDate.formatLong())
        view.findViewById<TextView>(R.id.rental_end_value).text =
            getString(R.string.rental_time_date, state.endDate.formatLong())
        view.findViewById<TextView>(R.id.rental_address).text = state.car.address
        view.findViewById<TextView>(R.id.rental_rent_days).text = days
        view.findViewById<TextView>(R.id.rental_rent_value).text = getString(R.string.money, cost.rentTotal)
        view.findViewById<TextView>(R.id.rental_insurance_days).text = days
        view.findViewById<TextView>(R.id.rental_insurance_value).text = getString(R.string.money, cost.insuranceTotal)
        view.findViewById<TextView>(R.id.rental_total_value).text = getString(R.string.money, cost.total)
        view.findViewById<TextView>(R.id.rental_deposit_value).text = getString(R.string.money, cost.deposit)
    }

    private fun showDatePicker() {
        val content = viewModel.state.value as? RentalUiState.Content ?: return

        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.rental_dates_title)
            .setSelection(Pair(content.startDate.toUtcMillis(), content.endDate.toUtcMillis()))
            .setCalendarConstraints(
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointForward.now())
                    .build()
            )
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            val start = selection.first ?: return@addOnPositiveButtonClickListener
            val end = selection.second ?: return@addOnPositiveButtonClickListener
            viewModel.onDatesSelected(start.toLocalDate(), end.toLocalDate())
        }
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

    companion object {
        const val ARG_CAR_ID = "car_id"
        private const val DATE_PICKER_TAG = "rental_dates"

        fun newInstance(carId: Long) = RentalFragment().apply {
            arguments = bundleOf(ARG_CAR_ID to carId)
        }
    }
}
