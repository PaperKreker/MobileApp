package com.example.labapp.ui.favorites

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.ui.cars.CarAdapter
import com.example.labapp.ui.cars.CarsListView
import com.example.labapp.ui.details.CarDetailsFragment
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.rental.RentalFragment
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.favorites_screen) {

    private val viewModel: FavoritesViewModel by viewModels { FavoritesViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val homeActivity = requireActivity() as HomeActivity
        val adapter = CarAdapter(
            onBookClick = { car -> homeActivity.openScreen(RentalFragment.newInstance(car.id)) },
            onDetailsClick = { car -> homeActivity.openScreen(CarDetailsFragment.newInstance(car.id)) }
        )
        val carsList = CarsListView(view, adapter, R.string.error_load_cars, R.string.bookmarks_empty) {
            viewModel.loadFavorites()
        }

        viewModel.loadFavorites()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { carsList.render(it) }
            }
        }
    }
}
