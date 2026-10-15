package com.example.labapp.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.labapp.R
import com.example.labapp.domain.model.Gender
import com.example.labapp.domain.model.UserProfile
import com.example.labapp.ui.main.MainActivity
import com.example.labapp.ui.messageRes
import com.example.labapp.ui.showAvatar
import kotlinx.coroutines.launch

class ProfileFragment : Fragment(R.layout.profile_screen) {

    private val viewModel: ProfileViewModel by viewModels { ProfileViewModel.Factory }

    private val pickAvatar = registerForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { viewModel.onAvatarPicked(it.toString()) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.profile_avatar).setOnClickListener {
            pickAvatar.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }
        view.findViewById<View>(R.id.profile_sign_out).setOnClickListener { viewModel.onSignOutClick() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.profile.collect { profile -> profile?.let { showProfile(view, it) } } }
                launch {
                    viewModel.errors.collect { error ->
                        Toast.makeText(requireContext(), error.messageRes(), Toast.LENGTH_LONG).show()
                    }
                }
                launch { viewModel.signedOut.collect { openStartScreen() } }
            }
        }
    }

    private fun showProfile(view: View, profile: UserProfile) {
        view.findViewById<ImageView>(R.id.profile_avatar_image).showAvatar(profile.avatar)
        view.findViewById<TextView>(R.id.profile_name).text = profile.name
        view.findViewById<TextView>(R.id.profile_email).text = profile.email

        val joinedText = view.findViewById<TextView>(R.id.profile_joined)
        val joinedAt = profile.joinedAt
        if (joinedAt != null) {
            val month = resources.getStringArray(R.array.months_prepositional)[joinedAt.monthValue - 1]
            joinedText.text = getString(R.string.profile_joined, month, joinedAt.year)
        }

        view.findViewById<TextView>(R.id.profile_gender_value).text = when (profile.gender) {
            Gender.MALE -> getString(R.string.gender_male)
            Gender.FEMALE -> getString(R.string.gender_female)
            null -> ""
        }
        view.findViewById<View>(R.id.profile_gender_row).visibility =
            if (profile.gender != null) View.VISIBLE else View.GONE

        view.findViewById<TextView>(R.id.profile_google_value).text =
            profile.googleEmail ?: getString(R.string.profile_not_connected)
    }

    private fun openStartScreen() {
        startActivity(
            Intent(requireContext(), MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }
}
