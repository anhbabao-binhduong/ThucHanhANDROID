package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale
import android.util.Log

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgAvatar: ShapeableImageView
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnLogout: MaterialButton

    // Rows & labels
    private lateinit var rowEditProfile: View
    private lateinit var rowSecurity: View
    private lateinit var rowNotifications: View
    private lateinit var rowDarkMode: View
    private lateinit var rowLanguage: View
    private lateinit var rowAbout: View
    private lateinit var tvRowEditProfile: TextView
    private lateinit var tvRowSecurity: TextView
    private lateinit var tvRowNotifications: TextView
    private lateinit var tvRowDarkMode: TextView
    private lateinit var tvRowLanguage: TextView
    private lateinit var tvRowAbout: TextView

    private lateinit var swNotify: MaterialSwitch
    private lateinit var swDarkMode: MaterialSwitch
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var tvLanguageValue: TextView

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private lateinit var prefs: SharedPreferences

    // Cờ để biết đang set switch từ code (không xử lý listener)
    private var isBindingDarkSwitch = false

    companion object {
        const val PREFS_NAME = "AppPreferences"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        const val KEY_DARK_MODE = "dark_mode_enabled"
        const val KEY_BUDGET_LIMIT = "budget_monthly_limit"
        const val KEY_LAST_WARNED_MONTH = "budget_last_warned"
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        setContentView(R.layout.activity_profile)

        bindViews()
        bindActions()
        setupBottomNavigation()
        loadPreferences()
        bindUserState()
        applyStaticTexts()
    }

    override fun onResume() {
        super.onResume()

        // Nếu Activity đang đóng thì khỏi làm gì
        if (isFinishing || isDestroyed) return

        val user = auth.currentUser
        if (user != null) {
            user.reload()
                .addOnCompleteListener {
                    // Callback có thể chạy sau khi Activity đã destroyed
                    if (!isFinishing && !isDestroyed) {
                        bindUserState()
                    }
                }
        } else {
            bindUserState()
        }

        // Cập nhật lại label ngôn ngữ
        updateLanguageRowValue()
    }

    private fun bindViews() {
        imgAvatar = findViewById(R.id.imgAvatar)
        tvUsername = findViewById(R.id.tvUsername)
        tvEmail = findViewById(R.id.tvEmail)
        btnLogin = findViewById(R.id.btnLogin)
        btnLogout = findViewById(R.id.btnLogout)

        rowEditProfile = findViewById(R.id.rowEditProfile)
        rowSecurity = findViewById(R.id.rowSecurity)
        rowNotifications = findViewById(R.id.rowNotifications)
        rowDarkMode = findViewById(R.id.rowDarkMode)
        rowLanguage = findViewById(R.id.rowLanguage)
        rowAbout = findViewById(R.id.rowAbout)

        tvRowEditProfile = findViewById(R.id.tvRowEditProfile)
        tvRowSecurity = findViewById(R.id.tvRowSecurity)
        tvRowNotifications = findViewById(R.id.tvRowNotifications)
        tvRowDarkMode = findViewById(R.id.tvRowDarkMode)
        tvRowLanguage = findViewById(R.id.tvRowLanguage)
        tvRowAbout = findViewById(R.id.tvRowAbout)

        swNotify = findViewById(R.id.swNotify)
        swDarkMode = findViewById(R.id.swDarkMode)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        tvLanguageValue = findViewById(R.id.tvLanguageValue)
    }

    private fun bindUserState() {
        val user = auth.currentUser

        if (user == null) {
            // Chưa đăng nhập
            tvUsername.text = getString(R.string.guest_user)
            tvEmail.text = "—"
            imgAvatar.setImageResource(R.drawable.ic_person_48)
            btnLogin.visibility = View.VISIBLE
            btnLogout.visibility = View.GONE
            return
        }

        // Đã đăng nhập
        tvUsername.text = user.displayName ?: makeNameFromEmail(user.email)
        tvEmail.text = user.email ?: "—"

        btnLogin.visibility = View.GONE
        btnLogout.visibility = View.VISIBLE

        // 💛 Load avatar từ Firestore
        val uid = user.uid
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { snap ->
                val avatarUrl = snap.getString("photoUrl")

                // Dùng ImageHelper để load ảnh
                ImageHelper.loadCircle(imgAvatar, avatarUrl)
            }
            .addOnFailureListener {
                // Lỗi Firestore → dùng fallback avatar mặc định
                ImageHelper.loadCircle(imgAvatar, null)
            }
    }


    private fun makeNameFromEmail(email: String?): String {
        if (email.isNullOrBlank()) return getString(R.string.default_user_name)
        val local = email.substringBefore('@')
        return local.split('.', '_', '-')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { c ->
                    if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString()
                }
            }
    }

    private fun bindActions() {
        btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnLogout.setOnClickListener { showLogoutConfirmation() }
        rowEditProfile.setOnClickListener { openEditProfile() }
        rowSecurity.setOnClickListener { openSecurity() }

        // Hàng cảnh báo vượt chi tiêu: chạm vào hàng để toggle
        rowNotifications.setOnClickListener { toggleNotifications() }

        // Công tắc cảnh báo
        swNotify.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationPreference(isChecked)
            Snackbar.make(
                findViewById(R.id.root),
                if (isChecked) getString(R.string.notif_on) else getString(R.string.notif_off),
                Snackbar.LENGTH_SHORT
            ).show()
        }

        // Dark Mode toggle: chạm vào hàng để toggle switch
        rowDarkMode.setOnClickListener { toggleDarkMode() }

        // Listener cho switch Dark Mode
        swDarkMode.setOnCheckedChangeListener { _, isChecked ->
            // Nếu đang set từ code (loadPreferences) thì bỏ qua
            if (isBindingDarkSwitch) return@setOnCheckedChangeListener

            // Nếu trạng thái mới giống với prefs hiện tại thì không cần gọi lại
            val currentPref = prefs.getBoolean(KEY_DARK_MODE, false)
            if (isChecked == currentPref) return@setOnCheckedChangeListener

            saveThemePreference(isChecked)
            setThemeMode(isChecked)
        }

        // Ngôn ngữ: mở dialog chọn Tiếng Việt / English
        rowLanguage.setOnClickListener {
            showLanguageDialog()
        }

        // Giới thiệu
        rowAbout.setOnClickListener { openAboutPage() }
    }

    // ========== DARK MODE ==========

    private fun toggleDarkMode() {
        swDarkMode.toggle()
    }

    private fun setThemeMode(isDarkMode: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
        // KHÔNG gọi recreate() ở đây, hệ thống tự lo
    }

    private fun saveThemePreference(isDarkMode: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, isDarkMode).apply()
    }

    // ========== APP LANGUAGES ==========

    private fun showLanguageDialog() {
        // Lấy language hiện tại từ AppCompat
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val currentTag = if (!currentLocales.isEmpty) {
            currentLocales.toLanguageTags()   // "vi" / "en"
        } else {
            Locale.getDefault().language
        }

        val items = arrayOf(
            getString(R.string.language_vi),  // Tiếng Việt
            getString(R.string.language_en)   // English
        )

        val checkedItem = if (currentTag.startsWith("en")) 1 else 0

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.choose_language))
            .setSingleChoiceItems(items, checkedItem) { dialog, which ->
                val langTag = if (which == 0) "vi" else "en"
                setAppLanguage(langTag)
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    private fun setAppLanguage(lang: String) {
        val appLocale = LocaleListCompat.forLanguageTags(lang) // "vi" hoặc "en"
        AppCompatDelegate.setApplicationLocales(appLocale)
        // AppCompat tự lưu + tự recreate Activity cần thiết
    }

    private fun updateLanguageRowValue() {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val tag = if (!currentLocales.isEmpty) {
            currentLocales.toLanguageTags()
        } else {
            Locale.getDefault().language
        }

        tvLanguageValue.text = if (tag.startsWith("en")) {
            getString(R.string.language_en)
        } else {
            getString(R.string.language_vi)
        }
    }

    // ========== PHẦN CŨ (logout, about, nav...) GIỮ NGUYÊN ==========

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout_confirm_title))
            .setMessage(getString(R.string.logout_confirm_message))
            .setPositiveButton(getString(R.string.logout)) { _, _ ->
                auth.signOut()
                Snackbar.make(
                    findViewById(R.id.root),
                    getString(R.string.signed_out),
                    Snackbar.LENGTH_SHORT
                ).show()
                bindUserState()  // UI quay về trạng thái chưa đăng nhập
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    private fun openEditProfile() {
        val user = auth.currentUser
        if (user == null) {
            Snackbar.make(
                findViewById(R.id.root),
                getString(R.string.need_login_to_edit),
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }
        startActivity(Intent(this, EditProfileActivity::class.java))
    }

    private fun openSecurity() {
        val user = auth.currentUser ?: run {
            Snackbar.make(
                findViewById(R.id.root),
                getString(R.string.need_login_feature),
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val hasPasswordProvider = user.providerData.any { it.providerId == "password" }

        if (hasPasswordProvider) {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        } else {
            Snackbar.make(
                findViewById(R.id.root),
                getString(R.string.login_with_provider, getProviderName(user)),
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    private fun getProviderName(user: com.google.firebase.auth.FirebaseUser): String =
        when {
            user.providerData.any { it.providerId == "google.com" } -> "Google"
            user.providerData.any { it.providerId == "facebook.com" } -> "Facebook"
            else -> getString(R.string.other_provider)
        }

    private fun toggleNotifications() {
        swNotify.toggle()
    }

    private fun saveNotificationPreference(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
    }

    private fun loadPreferences() {
        // Load notification preference
        val notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        swNotify.isChecked = notificationsEnabled

        // Load dark mode preference
        val darkModeEnabled = prefs.getBoolean(KEY_DARK_MODE, false)

        // Đánh dấu đang binding để listener không bắn
        isBindingDarkSwitch = true
        swDarkMode.isChecked = darkModeEnabled
        isBindingDarkSwitch = false
    }

    /** Set label cố định bằng strings.xml */
    private fun applyStaticTexts() {
        tvRowEditProfile.text   = getString(R.string.edit_profile)
        tvRowSecurity.text      = getString(R.string.security)
        tvRowNotifications.text = getString(R.string.notifications)
        tvRowDarkMode.text      = getString(R.string.dark_mode)
        tvRowLanguage.text      = getString(R.string.language)
        tvRowAbout.text         = getString(R.string.about)

        btnLogin.text  = getString(R.string.login)
        btnLogout.text = getString(R.string.logout)

        updateLanguageRowValue()
    }

    // Bottom sheet Giới thiệu
    private fun openAboutPage() {
        try {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.dialog_about, null)
            dialog.setContentView(view)

            // Set version info
            val tvVersion = view.findViewById<TextView>(R.id.tvAppVersion)
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            val version = packageInfo.versionName ?: "1.0.0"
            tvVersion.text = getString(R.string.app_version_label, version)

            // Set click listeners
            view.findViewById<View>(R.id.chipTerms).setOnClickListener {
                openUrl("https://example.com/terms")
            }
            view.findViewById<View>(R.id.chipPrivacy).setOnClickListener {
                openUrl("https://example.com/privacy")
            }
            view.findViewById<View>(R.id.chipSupport).setOnClickListener {
                contactSupport()
            }
            view.findViewById<View>(R.id.chipRate).setOnClickListener {
                rateApp()
            }
            view.findViewById<View>(R.id.btnShare).setOnClickListener {
                shareApp()
            }

            dialog.show()

        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi mở About: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e("ProfileActivity", "Error opening About dialog", e)
        }
    }

    private fun openUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }.onFailure {
            Toast.makeText(this, getString(R.string.cannot_open_page), Toast.LENGTH_SHORT).show()
        }
    }

    private fun contactSupport() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@example.com")
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_subject))
        }
        runCatching { startActivity(intent) }
            .onFailure {
                Toast.makeText(
                    this,
                    getString(R.string.no_email_app),
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun rateApp() {
        val appPackageName = packageName
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackageName")))
        }.onFailure {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")
                )
            )
        }
    }

    private fun shareApp() {
        val appPackageName = packageName
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                getString(R.string.share_app_text, appPackageName)
            )
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_app_title)))
    }

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_account
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    finish()
                    true
                }
                R.id.nav_statistics -> {
                    startActivity(
                        Intent(this, StatisticActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    finish()
                    true
                }
                R.id.nav_tips -> {
                    startActivity(Intent(this, TipsActivity::class.java))
                    true
                }
                R.id.nav_account -> true
                else -> false
            }
        }
    }
}
