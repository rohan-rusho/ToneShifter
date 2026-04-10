package com.aappultra56projihhmyroh.toneshifter

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.aappultra56projihhmyroh.toneshifter.databinding.ActivityMainBinding
import com.aappultra56projihhmyroh.toneshifter.ui.adapter.MainPagerAdapter
import com.aappultra56projihhmyroh.toneshifter.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupViewPager()
        setupBottomNavigation()
    }

    private fun setupViewPager() {
        val adapter = MainPagerAdapter(this)
        binding.viewPager.adapter = adapter
        binding.viewPager.offscreenPageLimit = 4
        
        // Disable overscroll glow effect
        binding.viewPager.getChildAt(0).overScrollMode = android.view.View.OVER_SCROLL_NEVER

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val itemId = when (position) {
                    0 -> R.id.navigation_dashboard
                    1 -> R.id.navigation_history
                    2 -> R.id.navigation_saved
                    3 -> R.id.navigation_settings
                    else -> R.id.navigation_dashboard
                }
                binding.bottomNav.selectedItemId = itemId
            }
        })
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> binding.viewPager.currentItem = 0
                R.id.navigation_history -> binding.viewPager.currentItem = 1
                R.id.navigation_saved -> binding.viewPager.currentItem = 2
                R.id.navigation_settings -> binding.viewPager.currentItem = 3
            }
            true
        }
    }
}
