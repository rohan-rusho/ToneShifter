package com.aappultra56projihhmyroh.toneshifter.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.aappultra56projihhmyroh.toneshifter.ui.dashboard.DashboardFragment
import com.aappultra56projihhmyroh.toneshifter.ui.history.HistoryFragment
import com.aappultra56projihhmyroh.toneshifter.ui.saved.SavedFragment
import com.aappultra56projihhmyroh.toneshifter.ui.settings.SettingsFragment

class MainPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardFragment()
            1 -> HistoryFragment()
            2 -> SavedFragment()
            3 -> SettingsFragment()
            else -> DashboardFragment()
        }
    }
}