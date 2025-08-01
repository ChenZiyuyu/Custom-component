package com.example.customcomponent

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.customcomponent.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tabTitles = listOf("头条", "推荐", "7x24", "股票", "期货", "美股", "日历", "视频", "社区")

        // 【修改点】在创建 Adapter 时，将 tabTitles 传进去
        val adapter = ViewPagerAdapter(this, tabTitles)

        binding.viewPager.adapter = adapter
        binding.tabLayout.setupWithViewPager(binding.viewPager, tabTitles)
        binding.tabLayout.setOverlay(binding.overlayBlock)
    }
}
