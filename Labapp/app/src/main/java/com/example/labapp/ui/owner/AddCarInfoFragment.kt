package com.example.labapp.ui.owner

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity

class AddCarInfoFragment : Fragment(R.layout.add_car_info_screen), FullScreenFragment {

    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    private lateinit var sendButton: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.add_car_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        sendButton = view.findViewById(R.id.add_car_send_button)

        bindInput(view, R.id.add_car_year_input, viewModel.year) { viewModel.year = it }
        bindInput(view, R.id.add_car_brand_input, viewModel.brand) { viewModel.brand = it }
        bindInput(view, R.id.add_car_model_input, viewModel.model) { viewModel.model = it }
        bindInput(view, R.id.add_car_mileage_input, viewModel.mileage) { viewModel.mileage = it }
        bindInput(view, R.id.add_car_price_input, viewModel.price) { viewModel.price = it }
        bindInput(view, R.id.add_car_description_input, viewModel.description) { viewModel.description = it }
        setupSpinner(
            view.findViewById(R.id.add_car_transmission_spinner),
            R.array.transmission_options,
            TRANSMISSION_CODES,
            viewModel.transmission
        ) { viewModel.transmission = it }
        setupSpinner(
            view.findViewById(R.id.add_car_fuel_spinner),
            R.array.fuel_options,
            FUEL_CODES,
            viewModel.fuel
        ) { viewModel.fuel = it }

        updateSendButton()
        sendButton.setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(AddCarPhotosFragment())
        }
    }

    private fun bindInput(view: View, inputId: Int, value: String, onChanged: (String) -> Unit) {
        val input = view.findViewById<EditText>(inputId)
        input.setText(value)
        input.doAfterTextChanged {
            onChanged(it.toString())
            updateSendButton()
        }
    }

    private fun setupSpinner(
        spinner: Spinner,
        itemsId: Int,
        codes: List<String>,
        selectedCode: String,
        onSelected: (String) -> Unit
    ) {
        val items = resources.getStringArray(itemsId).toList()
        val hintColor = ContextCompat.getColor(requireContext(), R.color.grey)
        val textColor = ContextCompat.getColor(requireContext(), R.color.black)

        val adapter = object : ArrayAdapter<String>(requireContext(), R.layout.item_spinner, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(if (position == HINT_POSITION) hintColor else textColor)
                return view
            }

            override fun isEnabled(position: Int): Boolean = position != HINT_POSITION
        }
        adapter.setDropDownViewResource(R.layout.item_spinner)
        spinner.adapter = adapter
        spinner.setSelection(codes.indexOf(selectedCode).coerceAtLeast(HINT_POSITION))

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                onSelected(codes[position])
                updateSendButton()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                onSelected("")
                updateSendButton()
            }
        }
    }

    private fun updateSendButton() {
        sendButton.isEnabled = viewModel.isInfoFilled()
    }

    private companion object {
        const val HINT_POSITION = 0
        val TRANSMISSION_CODES = listOf("", "А/Т", "М/Т")
        val FUEL_CODES = listOf("", "Бензин", "Дизель", "Электро", "Гибрид")
    }
}
