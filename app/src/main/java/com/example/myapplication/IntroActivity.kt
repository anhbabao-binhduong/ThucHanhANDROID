package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.auth.FirebaseAuth

class IntroActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: Button
    private lateinit var btnSkip: TextView
    private lateinit var dotsIndicator: LinearLayout
    private lateinit var adapter: IntroAdapter

    private val auth = FirebaseAuth.getInstance()
    private val introItems = mutableListOf<IntroItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kiểm tra đã đăng nhập chưa
        if (isLoggedIn()) {
            startMainActivity()
            return
        }

        setContentView(R.layout.activity_intro)

        initViews()
        setupIntroItems()
        setupViewPager()
        setupListeners()
    }

    private fun initViews() {
        viewPager = findViewById(R.id.viewPager)
        btnNext = findViewById(R.id.btnNext)
        btnSkip = findViewById(R.id.btnSkip)
        dotsIndicator = findViewById(R.id.dotsIndicator)
    }

    private fun setupIntroItems() {
        introItems.add(
            IntroItem(
                icon = R.drawable.ic_wallett,
                title = getString(R.string.intro_title_1),
                description = getString(R.string.intro_desc_1),
                background = R.drawable.intro11  // Ảnh intro1.jpg
            )
        )

        introItems.add(
            IntroItem(
                icon = R.drawable.ic_chart,
                title = getString(R.string.intro_title_2),
                description = getString(R.string.intro_desc_2),
                background = R.drawable.coinintro  // Ảnh intro2.jpg
            )
        )
    }

    private fun setupViewPager() {
        adapter = IntroAdapter(introItems)
        viewPager.adapter = adapter

        setupDotsIndicator()
        setCurrentIndicator(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setCurrentIndicator(position)
                btnNext.text = if (position == introItems.size - 1) {
                    getString(R.string.get_started)
                } else {
                    getString(R.string.next)
                }
            }
        })
    }

    private fun setupDotsIndicator() {
        val dots = Array(introItems.size) { ImageView(this) }

        dots.forEach { dot ->
            dot.setImageDrawable(
                ContextCompat.getDrawable(this, R.drawable.dot_inactive)
            )

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)

            dotsIndicator.addView(dot, params)
        }
    }

    private fun setCurrentIndicator(position: Int) {
        val childCount = dotsIndicator.childCount
        for (i in 0 until childCount) {
            val dot = dotsIndicator.getChildAt(i) as ImageView
            val drawable = if (i == position) {
                R.drawable.dot_active
            } else {
                R.drawable.dot_inactive
            }
            dot.setImageDrawable(ContextCompat.getDrawable(this, drawable))
        }
    }

    private fun setupListeners() {
        btnNext.setOnClickListener {
            if (viewPager.currentItem < introItems.size - 1) {
                viewPager.currentItem = viewPager.currentItem + 1
            } else {
                startLoginActivity()
            }
        }

        btnSkip.setOnClickListener {
            startLoginActivity()
        }
    }

    /**
     * Kiểm tra người dùng đã đăng nhập chưa
     */
    private fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Chuyển đến màn hình đăng nhập
     */
    private fun startLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    /**
     * Chuyển đến màn hình chính
     */
    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}