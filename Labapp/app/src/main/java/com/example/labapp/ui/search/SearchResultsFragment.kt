package com.example.labapp.ui.search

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
import com.example.labapp.ui.cars.CarAdapter
import com.example.labapp.ui.cars.CarsListView
import com.example.labapp.ui.details.CarDetailsFragment
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.rental.RentalFragment
import kotlinx.coroutines.launch

class SearchResultsFragment : Fragment(R.layout.search_results_screen) {

    private val viewModel: SearchResultsViewModel by viewModels { SearchResultsViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.search_results_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        val homeActivity = requireActivity() as HomeActivity
        val adapter = CarAdapter(
            onBookClick = { car -> homeActivity.openScreen(RentalFragment.newInstance(car.id)) },
            onDetailsClick = { car -> homeActivity.openScreen(CarDetailsFragment.newInstance(car.id)) }
        )
        val carsList = CarsListView(view, adapter, R.string.error_search_cars) { viewModel.search() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { carsList.render(it) }
            }
        }
    }

    companion object {
        const val ARG_QUERY = "query"

        fun newInstance(query: String) = SearchResultsFragment().apply {
            arguments = bundleOf(ARG_QUERY to query)
        }
    }
}
