package com.example.labapp.ui

import androidx.annotation.StringRes
import com.example.labapp.R
import com.example.labapp.domain.model.RemoteError

@StringRes
fun RemoteError.messageRes(): Int = when (this) {
    RemoteError.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
    RemoteError.USER_ALREADY_EXISTS -> R.string.error_user_already_exists
    RemoteError.WEAK_PASSWORD -> R.string.error_weak_password
    RemoteError.EMAIL_CONFIRMATION_REQUIRED -> R.string.error_email_confirmation_required
    RemoteError.NETWORK -> R.string.error_network
    RemoteError.GOOGLE_NOT_CONFIGURED -> R.string.error_google_not_configured
    RemoteError.NO_GOOGLE_ACCOUNT -> R.string.error_no_google_account
    RemoteError.GOOGLE_SIGN_IN_FAILED -> R.string.error_google_sign_in_failed
    RemoteError.UNKNOWN -> R.string.error_unknown
}
