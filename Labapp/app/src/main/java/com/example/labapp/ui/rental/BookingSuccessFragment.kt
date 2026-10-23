package com.example.labapp.ui.rental

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.labapp.R
import com.example.labapp.ui.bookings.MyBookingsFragment
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity

class BookingSuccessFragment : Fragment(R.layout.booking_success_screen), FullScreenFragment {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val homeActivity = requireActivity() as HomeActivity

        view.findViewById<View>(R.id.success_home_button).setOnClickListener {
            homeActivity.openTab(R.id.nav_home)
        }
        view.findViewById<View>(R.id.success_bookings_link).setOnClickListener {
            homeActivity.openTab(R.id.nav_home)
            homeActivity.openScreen(MyBookingsFragment())
        }
    }
}
