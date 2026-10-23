package com.example.labapp.ui.cars

import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labapp.R

class CarsListView(
    root: View,
    private val adapter: CarAdapter,
    private val errorMessage: Int,
    private val emptyMessage: Int = R.string.search_empty,
    onRetryClick: () -> Unit
) {
    private val recyclerView: RecyclerView = root.findViewById(R.id.cars_list)
    private val progress: ProgressBar = root.findViewById(R.id.cars_progress)
    private val errorBlock: View = root.findViewById(R.id.cars_error)
    private val errorText: TextView = root.findViewById(R.id.cars_error_text)
    private val emptyText: TextView = root.findViewById(R.id.cars_empty)

    init {
        recyclerView.layoutManager = LinearLayoutManager(root.context)
        recyclerView.adapter = adapter
        root.findViewById<Button>(R.id.cars_retry_button).setOnClickListener { onRetryClick() }
    }

    fun render(state: CarsUiState) {
        progress.visibility = if (state is CarsUiState.Loading) View.VISIBLE else View.GONE
        errorBlock.visibility = if (state is CarsUiState.Error) View.VISIBLE else View.GONE
        errorText.setText(errorMessage)
        emptyText.setText(emptyMessage)

        val cars = (state as? CarsUiState.Content)?.cars.orEmpty()
        adapter.submitList(cars)
        recyclerView.visibility = if (cars.isNotEmpty()) View.VISIBLE else View.GONE
        emptyText.visibility = if (state is CarsUiState.Content && cars.isEmpty()) View.VISIBLE else View.GONE
    }
}
