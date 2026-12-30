package io.legado.app.ui.rss

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.widget.Toolbar
import io.legado.app.help.config.AppConfig
import io.legado.app.ui.widget.TitleBar

/**
 * 订阅内容页 / 订阅文章列表页的标题栏自动隐藏控制器。
 * 默认隐藏标题栏，把高度让给页面内容；右侧贴边的小竖条用于重新显示/隐藏。
 */
class RssTitleBarAutoHide(
    private val activity: Activity,
    private val titleBar: TitleBar,
    private val insetView: View,
    private val handleParent: ViewGroup,
    private val handleIndex: Int? = null,
) {
    private var statusBarHeight = 0
    private var installed = false

    private fun dp(value: Int): Int {
        return (value * activity.resources.displayMetrics.density).toInt()
    }

    fun install() {
        if (installed) return
        installed = true

        statusBarHeight = if (AppConfig.immNavigationBar) {
            val resId = activity.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (resId > 0) activity.resources.getDimensionPixelSize(resId) else 0
        } else {
            0
        }

        // 先不可见，保留可测量的高度，等布局完成后再真正隐藏。
        titleBar.visibility = View.INVISIBLE
        handleParent.post {
            hideBar()
            val barHeight = if (titleBar.height > 0) titleBar.height else statusBarHeight + dp(56)
            val center = statusBarHeight + (barHeight - statusBarHeight) / 2
            val handle = createHandle()
            val lp = FrameLayout.LayoutParams(
                dp(16),
                dp(44),
                Gravity.TOP or Gravity.END,
            ).apply {
                topMargin = center - dp(22)
            }
            if (handleIndex != null) {
                handleParent.addView(handle, handleIndex, lp)
            } else {
                handleParent.addView(handle, lp)
            }
            setupArrow()
        }
    }

    private fun createHandle(): FrameLayout {
        val handle = FrameLayout(activity).apply {
            elevation = dp(10).toFloat()
            setOnClickListener { toggle() }
        }
        val bar = View(activity).apply {
            background = GradientDrawable().apply {
                setColor(0x66888888)
                cornerRadius = dp(2).toFloat()
            }
        }
        handle.addView(
            bar,
            FrameLayout.LayoutParams(
                dp(4),
                dp(32),
                Gravity.END or Gravity.CENTER_VERTICAL,
            ),
        )
        return handle
    }

    private fun setupArrow() {
        titleBar.setNavigationOnClickListener { hideBar() }
        try {
            val field = Toolbar::class.java.getDeclaredField("mNavButtonView")
            field.isAccessible = true
            (field.get(titleBar.toolbar) as? View)?.rotation = 180f
        } catch (_: Throwable) {
        }
    }

    private fun hideBar() {
        titleBar.visibility = View.GONE
        insetView.setPadding(0, statusBarHeight, 0, 0)
    }

    private fun showBar() {
        titleBar.visibility = View.VISIBLE
        insetView.setPadding(0, 0, 0, 0)
    }

    private fun toggle() {
        if (titleBar.visibility == View.VISIBLE) hideBar() else showBar()
    }
}
