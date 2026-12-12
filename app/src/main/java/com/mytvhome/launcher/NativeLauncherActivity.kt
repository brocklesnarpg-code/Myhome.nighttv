package com.mytvhome.launcher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast

class NativeLauncherActivity : Activity() {

    private val apps = mutableListOf<android.content.pm.ResolveInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        createHomeScreen()
    }

    private fun createHomeScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(55, 35, 55, 35)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 13, 29), Color.rgb(23, 30, 52))
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val profile = TextView(this).apply {
            text = "MYTVHOME  •  PROFILE"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val clock = TextClock(this).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            textSize = 25f
            setTextColor(Color.WHITE)
        }

        val settings = Button(this).apply {
            text = "⚙ Settings"
            setOnClickListener {
                Toast.makeText(
                    this@NativeLauncherActivity,
                    "Settings coming in the next milestone",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        header.addView(profile, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(clock)
        header.addView(settings)

        root.addView(header)

        val welcome = TextView(this).apply {
            text = "Welcome Home"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 45, 0, 20)
        }
        root.addView(welcome)

        val nowPlaying = TextView(this).apply {
            text = "NOW PLAYING\nNothing playing right now"
            textSize = 19f
            setTextColor(Color.LTGRAY)
            setPadding(0, 15, 0, 35)
        }
        root.addView(nowPlaying)

        val appsTitle = TextView(this).apply {
            text = "YOUR APPS"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(appsTitle)

        val appGrid = GridLayout(this).apply {
            columnCount = 5
            rowCount = GridLayout.UNDEFINED
            useDefaultMargins = true
        }

        loadInstalledApps()

        apps.take(20).forEach { app ->
            val appButton = Button(this).apply {
                text = app.loadLabel(packageManager).toString()
                textSize = 16f
                isFocusable = true
                isFocusableInTouchMode = true

                setOnClickListener {
                    val packageName = app.activityInfo.packageName
                    val launchIntent =
                        packageManager.getLaunchIntentForPackage(packageName)

                    if (launchIntent != null) {
                        startActivity(launchIntent)
                    }
                }
            }

            appGrid.addView(
                appButton,
                GridLayout.LayoutParams().apply {
                    width = 220
                    height = 105
                }
            )
        }

        root.addView(
            appGrid,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val keepWatching = TextView(this).apply {
            text = "KEEP WATCHING\nYour next episode will appear here."
            textSize = 18f
            setTextColor(Color.LTGRAY)
            setPadding(0, 25, 0, 0)
        }

        root.addView(keepWatching)

        setContentView(root)
    }

    private fun loadInstalledApps() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }

        apps.clear()
        apps.addAll(packageManager.queryIntentActivities(intent, 0))

        if (apps.isEmpty()) {
            val fallback = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            apps.addAll(packageManager.queryIntentActivities(fallback, 0))
        }
    }
}