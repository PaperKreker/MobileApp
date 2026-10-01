package com.example.labapp
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.content.edit
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.labapp.ui.onboarding.OnboardingAdapter
import com.example.labapp.ui.onboarding.OnboardingPage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showLoadingScreen()
    }

    private fun showLoadingScreen() {
        setContentView(R.layout.loading_screen)

        lifecycleScope.launch {
            delay(LOADING_DURATION_MS)
            if (checkInternetConnection()) {
                if (isSkipOnboarding()) {
                    showMain()
                } else {
                    showOnboarding()
                }

            } else {
                showNoConnectionScreen()
            }
        }
    }

    private fun showNoConnectionScreen() {
        setContentView(R.layout.no_connection_screen)

        findViewById<Button>(R.id.retry_button).setOnClickListener {
            showLoadingScreen()
        }
    }

    private fun showOnboarding() {
        setContentView(R.layout.onboarding_screen)

        val pages = listOf(
            OnboardingPage(R.drawable.onboarding_1, R.string.onboarding_title_1, R.string.onboarding_desc_1),
            OnboardingPage(R.drawable.onboarding_2, R.string.onboarding_title_2, R.string.onboarding_desc_2),
            OnboardingPage(R.drawable.onboarding_3, R.string.onboarding_title_3, R.string.onboarding_desc_3)
        )

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val nextButton = findViewById<Button>(R.id.next_button)
        val skipButton = findViewById<TextView>(R.id.skip_button)
        val indicator = findViewById<LinearLayout>(R.id.indicator)

        viewPager.adapter = OnboardingAdapter(pages)
        val dots = createIndicatorDots(indicator, pages.size)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val isLast = position == pages.lastIndex
                nextButton.setText(if (isLast) R.string.onboarding_start else R.string.onboarding_next)
                updateIndicator(dots, position)
            }
        })

        nextButton.setOnClickListener {
            if (viewPager.currentItem < pages.lastIndex) {
                viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }

        skipButton.setOnClickListener { finishOnboarding() }
    }

    private fun showMain() {
        setContentView(R.layout.main_screen)
    }

    private fun isSkipOnboarding(): Boolean =
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getBoolean(KEY_ONBOARDING_DONE, false)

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

    private fun finishOnboarding() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit {
            putBoolean(KEY_ONBOARDING_DONE, true)
        }
        showMain()
    }

    fun checkInternetConnection() : Boolean {
        val connectivityManager = getSystemService(ConnectivityManager::class.java)

        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        return hasInternet
    }

    private companion object {
        const val LOADING_DURATION_MS = 2000L
        const val PREFS_NAME = "app_prefs"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}
