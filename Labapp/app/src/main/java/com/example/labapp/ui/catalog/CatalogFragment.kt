package com.example.labapp.ui.catalog

import android.os.Bundle
import android.view.View
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.ui.cars.CarAdapter
import com.example.labapp.ui.cars.CarsListView
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.search.SearchResultsFragment
import kotlinx.coroutines.launch

class CatalogFragment : Fragment(R.layout.catalog_screen) {

    private val viewModel: CatalogViewModel by viewModels { CatalogViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CarAdapter(
            onBookClick = { showInDevelopment() },
            onDetailsClick = { showInDevelopment() }
        )
        val carsList = CarsListView(view, adapter, R.string.error_load_cars) { viewModel.loadCars() }

        val searchView = view.findViewById<SearchView>(R.id.search_view)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (query.isNullOrBlank()) return true
                searchView.clearFocus()
                (requireActivity() as HomeActivity).openScreen(SearchResultsFragment.newInstance(query))
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { carsList.render(it) }
            }
        }
    }

    private fun showInDevelopment() {
        Toast.makeText(requireContext(), R.string.in_development, Toast.LENGTH_SHORT).show()
    }
}
