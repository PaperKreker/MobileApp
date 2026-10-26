package com.example.labapp.ui.owner

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity

class CarAddedFragment : Fragment(R.layout.car_added_screen), FullScreenFragment {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.car_added_home_button).setOnClickListener {
            (requireActivity() as HomeActivity).openTab(R.id.nav_home)
        }
    }
}
