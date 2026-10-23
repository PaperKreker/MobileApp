package com.example.labapp.ui.home

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.labapp.R
import com.example.labapp.ui.catalog.CatalogFragment
import com.example.labapp.ui.favorites.FavoritesFragment
import com.example.labapp.ui.settings.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.home_screen)

        bottomNav = findViewById(R.id.bottom_nav)
        bottomNav.itemIconTintList = null
        bottomNav.setOnItemSelectedListener { item ->
            showTab(createTab(item.itemId))
            true
        }
        bottomNav.setOnItemReselectedListener { }

        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(fm: FragmentManager, fragment: Fragment) {
                    setBottomNavVisible(fragment !is FullScreenFragment)
                }
            },
            false
        )

        if (savedInstanceState == null) {
            showTab(CatalogFragment())
        }
    }

    fun openScreen(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.home_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun openScreenWithoutBack(fragment: Fragment) {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.home_container, fragment)
            .commit()
    }

    fun openTab(itemId: Int) {
        if (bottomNav.selectedItemId == itemId) {
            showTab(createTab(itemId))
        } else {
            bottomNav.selectedItemId = itemId
        }
    }

    private fun setBottomNavVisible(visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        bottomNav.visibility = visibility
        findViewById<View>(R.id.bottom_nav_divider).visibility = visibility
    }

    private fun createTab(itemId: Int): Fragment = when (itemId) {
        R.id.nav_home -> CatalogFragment()
        R.id.nav_bookmarks -> FavoritesFragment()
        else -> SettingsFragment()
    }

    private fun showTab(fragment: Fragment) {
        openScreenWithoutBack(fragment)
    }
}
