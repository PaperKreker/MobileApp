package com.example.labapp.ui.owner

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity

class AddCarAddressFragment : Fragment(R.layout.add_car_address_screen), FullScreenFragment {

    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.add_car_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        val nextButton = view.findViewById<Button>(R.id.add_car_address_next_button)
        val addressInput = view.findViewById<EditText>(R.id.add_car_address_input)

        addressInput.setText(viewModel.address)
        nextButton.isEnabled = viewModel.isAddressFilled()
        addressInput.doAfterTextChanged {
            viewModel.address = it.toString()
            nextButton.isEnabled = viewModel.isAddressFilled()
        }

        nextButton.setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(AddCarInfoFragment())
        }
    }
}
