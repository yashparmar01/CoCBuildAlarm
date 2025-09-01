package com.yash.cocalarm

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class AccountsPagerAdapter(activity: FragmentActivity, private val accounts: MutableList<Account>) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = accounts.size
    override fun createFragment(position: Int): Fragment = AccountFragment.create(position, accounts[position].id)
}
