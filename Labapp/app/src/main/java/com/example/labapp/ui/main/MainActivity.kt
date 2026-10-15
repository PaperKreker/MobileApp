package com.example.labapp.ui.main

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Outline
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import com.example.labapp.R
import com.example.labapp.domain.model.Gender
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.SignInData
import com.example.labapp.domain.model.SignInField
import com.example.labapp.domain.model.SignUpData
import com.example.labapp.domain.model.SignUpField
import com.example.labapp.domain.model.SignUpStep
import com.example.labapp.domain.model.ValidationError
import com.example.labapp.ui.auth.GoogleSignInClient
import com.example.labapp.ui.home.HomeActivity
import com.example.labapp.ui.messageRes
import com.example.labapp.ui.onboarding.OnboardingAdapter
import com.example.labapp.ui.onboarding.onboardingPages
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    private val googleSignInClient by lazy { GoogleSignInClient(this) }

    private val pickAvatar = registerForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { onPhotoPicked(SignUpField.AVATAR, it) { value -> copy(avatarUri = value) } }
    }

    private val pickLicensePhoto = registerForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { onPhotoPicked(SignUpField.LICENSE_PHOTO, it) { value -> copy(licensePhotoUri = value) } }
    }

    private val pickPassportPhoto = registerForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { onPhotoPicked(SignUpField.PASSPORT_PHOTO, it) { value -> copy(passportPhotoUri = value) } }
    }

    private val signInErrorViews = mapOf(
        SignInField.EMAIL to (R.id.login_email_input to R.id.login_email_error),
        SignInField.PASSWORD to (R.id.login_password_input to R.id.login_password_error)
    )

    private val signUpErrorViews = mapOf(
        SignUpField.EMAIL to (R.id.sign_up_email_input to R.id.sign_up_email_error),
        SignUpField.PASSWORD to (R.id.sign_up_password_input to R.id.sign_up_password_error),
        SignUpField.REPEAT_PASSWORD to (R.id.sign_up_repeat_password_input to R.id.sign_up_repeat_password_error),
        SignUpField.TERMS to (null to R.id.sign_up_terms_error),
        SignUpField.LAST_NAME to (R.id.sign_up_last_name_input to R.id.sign_up_last_name_error),
        SignUpField.FIRST_NAME to (R.id.sign_up_first_name_input to R.id.sign_up_first_name_error),
        SignUpField.BIRTH_DATE to (R.id.sign_up_birth_date_input to R.id.sign_up_birth_date_error),
        SignUpField.GENDER to (null to R.id.sign_up_gender_error),
        SignUpField.LICENSE_NUMBER to (R.id.sign_up_license_number_input to R.id.sign_up_license_number_error),
        SignUpField.LICENSE_ISSUE_DATE to (R.id.sign_up_license_date_input to R.id.sign_up_license_date_error),
        SignUpField.LICENSE_PHOTO to (null to R.id.sign_up_license_photo_error),
        SignUpField.PASSPORT_PHOTO to (null to R.id.sign_up_passport_photo_error)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(this) {
            if (!viewModel.onBackClick()) {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect(::render) }
                launch { viewModel.isRequestInProgress.collect(::renderRequestInProgress) }
                launch { viewModel.remoteErrors.collect(::showRemoteError) }
                launch { viewModel.signInErrors.collect { renderErrors(it, signInErrorViews) } }
                launch { viewModel.signUpErrors.collect { renderErrors(it, signUpErrorViews) } }
            }
        }
    }

    private fun render(state: MainUiState) {
        when (state) {
            MainUiState.Loading -> setContentView(R.layout.loading_screen)
            MainUiState.NoConnection -> showNoConnectionScreen()
            MainUiState.Onboarding -> showOnboarding()
            MainUiState.Main -> openHome()
            MainUiState.Auth -> showAuth()
            MainUiState.SignIn -> showSignIn()
            is MainUiState.SignUp -> showSignUp(state.step)
            MainUiState.Congratulations -> showCongratulations()
        }
    }

    private fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    private fun showNoConnectionScreen() {
        setContentView(R.layout.no_connection_screen)

        findViewById<Button>(R.id.retry_button).setOnClickListener {
            viewModel.onRetryClick()
        }
    }

    private fun showOnboarding() {
        setContentView(R.layout.onboarding_screen)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val nextButton = findViewById<Button>(R.id.next_button)
        val skipButton = findViewById<TextView>(R.id.skip_button)
        val indicator = findViewById<LinearLayout>(R.id.indicator)

        viewPager.adapter = OnboardingAdapter(onboardingPages)
        val dots = createIndicatorDots(indicator, onboardingPages.size)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                viewModel.onOnboardingPageSelected(position)
                val isLast = position == onboardingPages.lastIndex
                nextButton.setText(if (isLast) R.string.onboarding_start else R.string.onboarding_next)
                updateIndicator(dots, position)
            }
        })
        viewPager.setCurrentItem(viewModel.onboardingPage, false)

        nextButton.setOnClickListener {
            if (viewPager.currentItem < onboardingPages.lastIndex) {
                viewPager.currentItem += 1
            } else {
                viewModel.onOnboardingFinished()
            }
        }

        skipButton.setOnClickListener { viewModel.onOnboardingFinished() }
    }

    private fun showAuth() {
        setContentView(R.layout.auth_screen)

        findViewById<Button>(R.id.auth_login_button).setOnClickListener { viewModel.onAuthSignInClick() }
        findViewById<Button>(R.id.auth_register_button).setOnClickListener { viewModel.onRegisterClick() }
    }

    private fun showSignIn() {
        setContentView(R.layout.sign_in_screen)
        val data = viewModel.signInData

        bindSignInInput(R.id.login_email_input, SignInField.EMAIL, data.email) { copy(email = it) }
        bindSignInInput(R.id.login_password_input, SignInField.PASSWORD, data.password) { copy(password = it) }

        findViewById<Button>(R.id.login_button).setOnClickListener { viewModel.onSignInClick() }
        findViewById<View>(R.id.login_google_button).setOnClickListener {
            lifecycleScope.launch { viewModel.onGoogleSignInResult(googleSignInClient.requestIdToken()) }
        }
        findViewById<TextView>(R.id.register_link).setOnClickListener { viewModel.onRegisterClick() }

        renderErrors(viewModel.signInErrors.value, signInErrorViews)
        renderRequestInProgress(viewModel.isRequestInProgress.value)
    }

    private fun showSignUp(step: SignUpStep) {
        val data = viewModel.signUpData

        when (step) {
            SignUpStep.ACCOUNT -> {
                setContentView(R.layout.sign_up_1_screen)
                bindSignUpInput(R.id.sign_up_email_input, SignUpField.EMAIL, data.email) { copy(email = it) }
                bindSignUpInput(R.id.sign_up_password_input, SignUpField.PASSWORD, data.password) { copy(password = it) }
                bindSignUpInput(R.id.sign_up_repeat_password_input, SignUpField.REPEAT_PASSWORD, data.repeatPassword) {
                    copy(repeatPassword = it)
                }
                findViewById<CheckBox>(R.id.terms_checkbox).apply {
                    isChecked = data.termsAccepted
                    setOnCheckedChangeListener { _, checked ->
                        viewModel.onSignUpDataChanged(SignUpField.TERMS) { copy(termsAccepted = checked) }
                    }
                }
                bindNextButton(R.id.sign_up_1_next_button)
            }

            SignUpStep.PERSONAL_DATA -> {
                setContentView(R.layout.sign_up_2_screen)
                bindSignUpInput(R.id.sign_up_last_name_input, SignUpField.LAST_NAME, data.lastName) { copy(lastName = it) }
                bindSignUpInput(R.id.sign_up_first_name_input, SignUpField.FIRST_NAME, data.firstName) { copy(firstName = it) }
                bindSignUpInput(R.id.sign_up_middle_name_input, SignUpField.MIDDLE_NAME, data.middleName) { copy(middleName = it) }
                bindDateInput(R.id.sign_up_birth_date_input, SignUpField.BIRTH_DATE, { birthDate }) { copy(birthDate = it) }
                findViewById<RadioGroup>(R.id.sign_up_gender_group).apply {
                    when (data.gender) {
                        Gender.MALE -> check(R.id.gender_male)
                        Gender.FEMALE -> check(R.id.gender_female)
                        null -> clearCheck()
                    }
                    setOnCheckedChangeListener { _, checkedId ->
                        val gender = if (checkedId == R.id.gender_male) Gender.MALE else Gender.FEMALE
                        viewModel.onSignUpDataChanged(SignUpField.GENDER) { copy(gender = gender) }
                    }
                }
                bindNextButton(R.id.sign_up_2_next_button)
            }

            SignUpStep.DOCUMENTS -> {
                setContentView(R.layout.sign_up_3_screen)
                findViewById<View>(R.id.sign_up_avatar).setOnClickListener { pickAvatar.launch(imageRequest()) }
                bindSignUpInput(R.id.sign_up_license_number_input, SignUpField.LICENSE_NUMBER, data.licenseNumber) {
                    copy(licenseNumber = it)
                }
                bindDateInput(R.id.sign_up_license_date_input, SignUpField.LICENSE_ISSUE_DATE, { licenseIssueDate }) {
                    copy(licenseIssueDate = it)
                }
                findViewById<View>(R.id.sign_up_license_photo).setOnClickListener { pickLicensePhoto.launch(imageRequest()) }
                findViewById<View>(R.id.sign_up_passport_photo).setOnClickListener { pickPassportPhoto.launch(imageRequest()) }
                renderSignUpPhotos()
                bindNextButton(R.id.sign_up_3_next_button)
            }
        }

        findViewById<View>(R.id.back_button).setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        renderErrors(viewModel.signUpErrors.value, signUpErrorViews)
        renderRequestInProgress(viewModel.isRequestInProgress.value)
    }

    private fun showCongratulations() {
        setContentView(R.layout.congratulations_screen)

        findViewById<Button>(R.id.congratulations_next_button).setOnClickListener {
            viewModel.onCongratulationsNextClick()
        }
    }

    private fun bindNextButton(buttonId: Int) {
        findViewById<Button>(buttonId).setOnClickListener { viewModel.onSignUpNextClick() }
    }

    private fun bindSignInInput(
        inputId: Int,
        field: SignInField,
        value: String,
        update: SignInData.(String) -> SignInData
    ) = bindTextInput(inputId, value) { text -> viewModel.onSignInDataChanged(field) { update(text) } }

    private fun bindSignUpInput(
        inputId: Int,
        field: SignUpField,
        value: String,
        update: SignUpData.(String) -> SignUpData
    ) = bindTextInput(inputId, value) { text -> viewModel.onSignUpDataChanged(field) { update(text) } }

    private fun bindTextInput(inputId: Int, value: String, onChanged: (String) -> Unit) {
        findViewById<TextInputEditText>(inputId).apply {
            setText(value)
            doAfterTextChanged { onChanged(it.toString()) }
        }
    }

    private fun bindDateInput(
        inputId: Int,
        field: SignUpField,
        value: SignUpData.() -> LocalDate?,
        update: SignUpData.(LocalDate) -> SignUpData
    ) {
        val input = findViewById<TextInputEditText>(inputId)
        input.setText(viewModel.signUpData.value()?.format(DATE_FORMATTER))

        input.setOnClickListener {
            val initial = viewModel.signUpData.value() ?: LocalDate.now()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = LocalDate.of(year, month + 1, day)
                    input.setText(date.format(DATE_FORMATTER))
                    viewModel.onSignUpDataChanged(field) { update(date) }
                },
                initial.year,
                initial.monthValue - 1,
                initial.dayOfMonth
            ).apply {
                datePicker.maxDate = System.currentTimeMillis()
            }.show()
        }
    }

    private fun imageRequest() = PickVisualMediaRequest(PickVisualMedia.ImageOnly)

    private fun onPhotoPicked(field: SignUpField, uri: Uri, update: SignUpData.(String) -> SignUpData) {
        viewModel.onSignUpDataChanged(field) { update(uri.toString()) }
        renderSignUpPhotos()
    }

    private fun renderSignUpPhotos() {
        val data = viewModel.signUpData
        val avatar = findViewById<ImageView>(R.id.sign_up_avatar_image) ?: return

        data.avatarUri?.let { uri ->
            avatar.scaleType = ImageView.ScaleType.CENTER_CROP
            avatar.outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
            avatar.clipToOutline = true
            avatar.setImageURI(uri.toUri())
        }
        showUploadedPhoto(R.id.sign_up_license_photo_image, R.id.sign_up_license_photo_text, data.licensePhotoUri)
        showUploadedPhoto(R.id.sign_up_passport_photo_image, R.id.sign_up_passport_photo_text, data.passportPhotoUri)
    }

    private fun showUploadedPhoto(imageId: Int, textId: Int, uri: String?) {
        if (uri == null) return

        findViewById<ImageView>(imageId).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipToOutline = true
            setImageURI(uri.toUri())
        }
        findViewById<TextView>(textId).setText(R.string.photo_uploaded)
    }

    private fun renderRequestInProgress(inProgress: Boolean) {
        listOf(R.id.login_button, R.id.login_google_button, R.id.sign_up_3_next_button).forEach { buttonId ->
            findViewById<View>(buttonId)?.apply {
                isEnabled = !inProgress
                alpha = if (inProgress) DISABLED_ALPHA else 1f
            }
        }
    }

    private fun showRemoteError(error: RemoteError) {
        Toast.makeText(this, error.messageRes(), Toast.LENGTH_LONG).show()
    }

    private fun <F> renderErrors(errors: Map<F, ValidationError>, errorViews: Map<F, Pair<Int?, Int>>) {
        errorViews.forEach { (field, views) ->
            val (inputId, errorId) = views
            if (findViewById<View>(errorId) != null) {
                showFieldError(inputId, errorId, errors[field])
            }
        }
    }

    private fun showFieldError(inputId: Int?, errorId: Int, error: ValidationError?) {
        inputId?.let {
            findViewById<TextInputEditText>(it).setBackgroundResource(
                if (error != null) R.drawable.bg_input_error else R.drawable.bg_input
            )
        }

        findViewById<TextView>(errorId).apply {
            text = error?.let(::errorText)
            visibility = if (error != null) View.VISIBLE else View.GONE
        }
    }

    private fun errorText(error: ValidationError): String = getString(
        when (error) {
            ValidationError.REQUIRED -> R.string.error_required
            ValidationError.EMAIL_EMPTY -> R.string.error_email_empty
            ValidationError.EMAIL_INVALID -> R.string.error_email_invalid
            ValidationError.PASSWORD_EMPTY -> R.string.error_password_empty
            ValidationError.PASSWORD_TOO_SHORT -> R.string.error_password_short
            ValidationError.PASSWORDS_NOT_MATCH -> R.string.error_passwords_not_match
            ValidationError.TERMS_NOT_ACCEPTED -> R.string.error_terms
            ValidationError.UNDERAGE -> R.string.error_underage
            ValidationError.DATE_IN_FUTURE -> R.string.error_date_in_future
            ValidationError.LICENSE_NUMBER_INVALID -> R.string.error_license_number
            ValidationError.PHOTO_REQUIRED -> R.string.error_photo_required
        }
    )

    private fun createIndicatorDots(container: LinearLayout, count: Int): List<View> {
        container.removeAllViews()
        return List(count) { index ->
            View(this).also { dot ->
                val params = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.indicator_inactive_width),
                    resources.getDimensionPixelSize(R.dimen.indicator_height)
                )
                if (index > 0) params.marginStart = resources.getDimensionPixelSize(R.dimen.indicator_spacing)
                container.addView(dot, params)
            }
        }
    }

    private fun updateIndicator(dots: List<View>, selected: Int) {
        dots.forEachIndexed { index, dot ->
            val isActive = index == selected
            dot.setBackgroundResource(if (isActive) R.drawable.indicator_active else R.drawable.indicator_inactive)
            dot.layoutParams = dot.layoutParams.apply {
                width = resources.getDimensionPixelSize(
                    if (isActive) R.dimen.indicator_active_width else R.dimen.indicator_inactive_width
                )
            }
        }
    }

    private companion object {
        val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        const val DISABLED_ALPHA = 0.5f
    }
}
