package com.example.labapp.ui.owner

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity

class BecomeOwnerFragment : Fragment(R.layout.become_owner_screen), FullScreenFragment {

    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.owner_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        view.findViewById<View>(R.id.owner_start_button).setOnClickListener {
            viewModel.start()
            (requireActivity() as HomeActivity).openScreen(AddCarAddressFragment())
        }
    }
}
