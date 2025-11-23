
package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var etCurrentPassword: TextInputEditText
    private lateinit var etNewPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnChangePassword: MaterialButton
    private lateinit var btnCancel: MaterialButton
    private lateinit var progressBar: ProgressBar

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        bindViews()
        bindActions()
    }

    private fun bindViews() {
        etCurrentPassword = findViewById(R.id.etCurrentPassword)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnCancel = findViewById(R.id.btnCancel)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun bindActions() {
        btnChangePassword.setOnClickListener {
            changePassword()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun changePassword() {
        val currentPassword = etCurrentPassword.text.toString()
        val newPassword = etNewPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        // Validate
        if (currentPassword.isBlank()) {
            etCurrentPassword.error = "Vui lòng nhập mật khẩu hiện tại"
            return
        }

        if (newPassword.isBlank()) {
            etNewPassword.error = "Vui lòng nhập mật khẩu mới"
            return
        }

        if (newPassword.length < 6) {
            etNewPassword.error = "Mật khẩu phải có ít nhất 6 ký tự"
            return
        }

        if (newPassword != confirmPassword) {
            etConfirmPassword.error = "Mật khẩu xác nhận không khớp"
            return
        }

        if (currentPassword == newPassword) {
            etNewPassword.error = "Mật khẩu mới phải khác mật khẩu cũ"
            return
        }

        setLoading(true)

        val user = auth.currentUser
        val email = user?.email

        if (email == null) {
            setLoading(false)
            showError("Không tìm thấy email")
            return
        }

        // Xác thực lại người dùng
        val credential = EmailAuthProvider.getCredential(email, currentPassword)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                // Đổi mật khẩu
                user.updatePassword(newPassword)
                    .addOnSuccessListener {
                        setLoading(false)
                        Snackbar.make(
                            findViewById(R.id.root),
                            "Đổi mật khẩu thành công",
                            Snackbar.LENGTH_SHORT
                        ).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        setLoading(false)
                        showError("Lỗi khi đổi mật khẩu: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                showError("Mật khẩu hiện tại không đúng")
            }
    }

    private fun showError(message: String) {
        Snackbar.make(findViewById(R.id.root), message, Snackbar.LENGTH_LONG).show()
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnChangePassword.isEnabled = !loading
        btnCancel.isEnabled = !loading
        etCurrentPassword.isEnabled = !loading
        etNewPassword.isEnabled = !loading
        etConfirmPassword.isEnabled = !loading
    }
}