package com.example.labapp.ui.details

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.labapp.R
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.rental.RentalFragment
import kotlinx.coroutines.launch

class CarDetailsFragment : Fragment(R.layout.car_details_screen) {

    private val viewModel: CarDetailsViewModel by viewModels { CarDetailsViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.details_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }
        view.findViewById<View>(R.id.details_favorite_button).setOnClickListener { viewModel.onFavoriteClick() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(view, it) } }
                launch {
                    viewModel.favoriteError.collect {
                        Toast.makeText(requireContext(), R.string.error_favorite, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun render(view: View, state: CarDetailsUiState) {
        view.findViewById<View>(R.id.details_progress).visibility =
            if (state is CarDetailsUiState.Loading) View.VISIBLE else View.GONE
        view.findViewById<View>(R.id.details_error).visibility =
            if (state is CarDetailsUiState.Error) View.VISIBLE else View.GONE

        val isContent = state is CarDetailsUiState.Content
        view.findViewById<View>(R.id.details_content).visibility = if (isContent) View.VISIBLE else View.GONE
        view.findViewById<View>(R.id.details_bottom_bar).visibility = if (isContent) View.VISIBLE else View.GONE
        view.findViewById<View>(R.id.details_favorite_button).visibility = if (isContent) View.VISIBLE else View.GONE
        if (state !is CarDetailsUiState.Content) return

        val car = state.car
        view.findViewById<ImageView>(R.id.details_image).load(car.imageUrl) {
            placeholder(R.drawable.ic_car_placeholder)
            error(R.drawable.ic_car_placeholder)
        }
        view.findViewById<TextView>(R.id.details_name).text = getString(R.string.booking_car_name, car.brand, car.model)
        view.findViewById<TextView>(R.id.details_address).text = car.address
        view.findViewById<TextView>(R.id.details_description).text = car.description
        view.findViewById<TextView>(R.id.details_price).text = getString(R.string.car_price_per_day_short, car.pricePerDay)
        view.findViewById<ImageButton>(R.id.details_favorite_button).setImageResource(
            if (state.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )
        view.findViewById<View>(R.id.details_book_button).setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(RentalFragment.newInstance(car.id))
        }
    }

    companion object {
        const val ARG_CAR_ID = "car_id"

        fun newInstance(carId: Long) = CarDetailsFragment().apply {
            arguments = bundleOf(ARG_CAR_ID to carId)
        }
    }
}
