package com.example.customcomponent

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.doOnLayout
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class CustomTabLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = com.google.android.material.R.attr.tabStyle
) : TabLayout(context, attrs, defStyle) {

    private var overlayBlock: View? = null
    private var internalScrollView: HorizontalScrollView? = null
    private var areListenersAttached = false

    init {}

    fun setOverlay(view: View) {
        this.overlayBlock = view
        if (!areListenersAttached) {
            areListenersAttached = true
            doOnLayout {
                internalScrollView = getChildAt(0) as? HorizontalScrollView
                internalScrollView?.setOnScrollChangeListener { _, _, _, _, _ ->
                    updateOverlayPosition()
                }
                addOnTabSelectedListener(object : OnTabSelectedListener {
                    override fun onTabSelected(tab: Tab?) {
                        tab?.let {
                            setTabTextStyle(it, R.style.MyCustomSelectedTabTextAppearance)
                            centerTab(it)
                            updateOverlayPosition()
                        }
                    }

                    override fun onTabUnselected(tab: Tab?) {
                        tab?.let {
                            setTabTextStyle(it, R.style.MyCustomTabTextAppearance)
                        }
                    }

                    override fun onTabReselected(tab: Tab?) {
                        tab?.let {
                            centerTab(it)
                            updateOverlayPosition()
                        }
                    }
                })
                updateOverlayPosition()
            }
        }
    }

    private fun updateOverlayPosition() {
        val overlay = overlayBlock ?: return
        val scrollView = internalScrollView ?: return
        val rightmostVisibleTab = (tabCount - 1 downTo 0)
            .asSequence()
            .mapNotNull { getTabAt(it) }
            .firstOrNull { it.view.left < (scrollView.scrollX + scrollView.width) }

        if (rightmostVisibleTab == null) {
            overlay.visibility = View.GONE
            return
        }
        val tabView = rightmostVisibleTab.view as? ViewGroup ?: return
        val textView = (0 until tabView.childCount)
            .map { tabView.getChildAt(it) }
            .firstOrNull { it is TextView } as? TextView ?: return

        textView.post {
            val textLayout = textView.layout
            // 【最终修正】只检查文本长度是否至少为2
            if (textLayout != null && textView.text.length >= 2) {

                // --- 【修正方案】宽度不再测量，而是根据字体大小估算，避免Bug ---
                // 通常一个汉字的宽度约等于字体大小，这里我们取90%作为一个合适的值
                val estimatedCharWidth = (textView.textSize * 0.9f).toInt()
                val overlayParams = overlay.layoutParams
                overlayParams.width = estimatedCharWidth
                overlay.layoutParams = overlayParams

                // --- 使用精确的位置计算 ---
                val charStartIndex = 1 // 目标是第二个字
                val charStartHorizontal = textLayout.getPrimaryHorizontal(charStartIndex)
                val textViewLeftInTab = textView.left.toFloat()
                val finalX = (tabView.left - scrollView.scrollX) + textViewLeftInTab + charStartHorizontal

                overlay.translationX = finalX
                overlay.translationY = 0f
                overlay.visibility = View.VISIBLE
            } else {
                overlay.visibility = View.GONE
            }
        }
    }

    fun setupWithViewPager(viewPager: ViewPager2, tabTitles: List<String>) {
        TabLayoutMediator(this, viewPager) { tab, position ->
            tab.text = tabTitles.getOrNull(position) ?: ""
        }.attach()
        post {
            updateTabWidths()
            for (i in 0 until tabCount) {
                getTabAt(i)?.let { tab ->
                    if (tab.isSelected) {
                        setTabTextStyle(tab, R.style.MyCustomSelectedTabTextAppearance)
                        centerTab(tab)
                    } else {
                        setTabTextStyle(tab, R.style.MyCustomTabTextAppearance)
                    }
                }
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw) {
            updateTabWidths()
        }
    }

    private fun updateTabWidths() {
        if (width <= 0) return
        val tabWidth = this.width / 5
        for (i in 0 until tabCount) {
            val tab = getTabAt(i)
            val tabView = tab?.view as? LinearLayout
            tabView?.let {
                val params = it.layoutParams
                params.width = tabWidth
                it.layoutParams = params
                it.minimumWidth = tabWidth
            }
        }
    }

    private fun setTabTextStyle(tab: Tab, styleId: Int) {
        val tabView = tab.view as? ViewGroup ?: return
        val textView = (0 until tabView.childCount)
            .map { tabView.getChildAt(it) }
            .firstOrNull { it is TextView } as? TextView
        textView?.setTextAppearance(styleId)
    }

    private fun centerTab(tab: Tab) {
        val tabStrip = this.getChildAt(0) as? HorizontalScrollView
        val tabView = tab.view
        val targetScrollX = tabView.left - (this.width - tabView.width) / 2
        tabStrip?.smoothScrollTo(targetScrollX, 0)
    }
}