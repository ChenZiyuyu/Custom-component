package com.example.customcomponent

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

// 【修改点】通过构造函数传入标题列表
class ViewPagerAdapter(activity: FragmentActivity, private val tabTitles: List<String>) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int {
        // 【修改点】返回列表的实际大小，而不是固定的数字
        return tabTitles.size
    }

    override fun createFragment(position: Int): Fragment {
        // 你可以根据 position 传递不同的标题给 Fragment，如果需要的话
        return ContentFragment.newInstance()
    }
}