package com.example.labapp.ui.settings

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.ui.bookings.MyBookingsFragment
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.messageRes
import com.example.labapp.ui.owner.BecomeOwnerFragment
import com.example.labapp.ui.profile.ProfileFragment
import com.example.labapp.ui.showAvatar
import kotlinx.coroutines.launch

class SettingsFragment : Fragment(R.layout.settings_screen) {

    private val viewModel: SettingsViewModel by viewModels { SettingsViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val avatarView = view.findViewById<ImageView>(R.id.settings_avatar)
        val nameView = view.findViewById<TextView>(R.id.settings_name)
        val emailView = view.findViewById<TextView>(R.id.settings_email)

        view.findViewById<View>(R.id.settings_profile).setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(ProfileFragment())
        }
        view.findViewById<View>(R.id.settings_bookings).setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(MyBookingsFragment())
        }
        view.findViewById<View>(R.id.settings_connect_car).setOnClickListener {
            (requireActivity() as HomeActivity).openScreen(BecomeOwnerFragment())
        }
        listOf(
            R.id.settings_theme,
            R.id.settings_notifications,
            R.id.settings_help,
            R.id.settings_invite
        ).forEach { itemId ->
            view.findViewById<View>(itemId).setOnClickListener {
                Toast.makeText(requireContext(), R.string.in_development, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.loadProfile()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.profile.collect { profile ->
                        avatarView.showAvatar(profile?.avatar)
                        nameView.text = profile?.name
                        emailView.text = profile?.email
                    }
                }
                launch {
                    viewModel.errors.collect { error ->
                        Toast.makeText(requireContext(), error.messageRes(), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
