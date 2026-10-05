package com.example.labapp.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import com.example.labapp.R
import com.example.labapp.ui.onboarding.OnboardingAdapter
import com.example.labapp.ui.onboarding.onboardingPages
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun render(state: MainUiState) {
        when (state) {
            MainUiState.Loading -> setContentView(R.layout.loading_screen)
            MainUiState.NoConnection -> showNoConnectionScreen()
            MainUiState.Onboarding -> showOnboarding()
            MainUiState.Main -> setContentView(R.layout.main_screen)
        }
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
}
