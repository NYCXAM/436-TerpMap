package com.example.terpmap

import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.terpmap.ui.map.CampusMapFragment
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {
    private lateinit var bannerContainer: FrameLayout
    private var banner: AdView? = null
    private var bannerLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        bannerContainer = findViewById(R.id.ad_banner_container)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.terpmap_screen_container, CampusMapFragment())
                .runOnCommit(::updateBannerVisibility)
                .commit()
        }

        supportFragmentManager.addOnBackStackChangedListener(::updateBannerVisibility)
        Thread {
            MobileAds.initialize(applicationContext) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) loadTestBanner()
                }
            }
        }.start()
    }

    private fun loadTestBanner() {
        val adView = AdView(this)
        adView.setAdSize(AdSize.BANNER)
        adView.adUnitId = TEST_BANNER_AD_UNIT_ID
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                bannerLoaded = true
                updateBannerVisibility()
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                bannerLoaded = false
                updateBannerVisibility()
                Log.w("TerpMapAds", "Test banner failed to load: ${error.code}")
            }
        }
        banner = adView
        bannerContainer.addView(
            adView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL,
            ),
        )
        adView.loadAd(AdRequest.Builder().build())
    }

    private fun updateBannerVisibility() {
        val screen = supportFragmentManager.findFragmentById(R.id.terpmap_screen_container)
        bannerContainer.isVisible = bannerLoaded && screen is CampusMapFragment
    }

    override fun onResume() {
        super.onResume()
        banner?.resume()
    }

    override fun onPause() {
        banner?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        bannerContainer.removeAllViews()
        banner?.destroy()
        banner = null
        super.onDestroy()
    }

    companion object {
        private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    }
}
