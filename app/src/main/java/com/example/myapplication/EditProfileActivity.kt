//
//package com.example.myapplication
//
//import android.net.Uri
//import android.os.Bundle
//import android.content.Intent
//import android.view.View
//import android.widget.ProgressBar
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//import com.bumptech.glide.Glide
//import com.google.android.material.button.MaterialButton
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.android.material.snackbar.Snackbar
//import com.google.android.material.textfield.TextInputEditText
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.auth.UserProfileChangeRequest
//import com.google.firebase.firestore.FirebaseFirestore
//
//class EditProfileActivity : AppCompatActivity() {
//
//    private lateinit var imgAvatar: ShapeableImageView
//    private lateinit var btnChangeAvatar: MaterialButton
//    private lateinit var etDisplayName: TextInputEditText
//    private lateinit var etEmail: TextInputEditText
//    private lateinit var btnSave: MaterialButton
//    private lateinit var btnCancel: MaterialButton
//    private lateinit var progressBar: ProgressBar
//
//    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
//    private val db by lazy { FirebaseFirestore.getInstance() }
//
//    private var uploadedAvatarUrl: String? = null   // URL sau khi upload Cloudinary
//
//    // >>> System Photo Picker – luôn hoạt động trên Android 13/14, không cần Gallery app
//    private val pickImage = registerForActivityResult(
//        ActivityResultContracts.GetContent()
//    ) { uri: Uri? ->
//        if (uri != null) {
//            // Preview trước
//            Glide.with(this).load(uri).placeholder(R.drawable.ic_person_48).into(imgAvatar)
//
//            // (tuỳ) giữ quyền đọc lâu dài nếu cần lưu uri này
//            try {
//                contentResolver.takePersistableUriPermission(
//                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
//                )
//            } catch (_: Exception) {}
//
//            // Upload Cloudinary
//            uploadAvatarToCloudinary(uri)
//        } else {
//            Snackbar.make(findViewById(R.id.root), "Chưa chọn ảnh", Snackbar.LENGTH_SHORT).show()
//        }
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_edit_profile)
//
//        bindViews()
//        loadCurrentData()
//        bindActions()
//    }
//
//    private fun bindViews() {
//        imgAvatar = findViewById(R.id.imgAvatar)
//        btnChangeAvatar = findViewById(R.id.btnChangeAvatar)
//        etDisplayName = findViewById(R.id.etDisplayName)
//        etEmail = findViewById(R.id.etEmail)
//        btnSave = findViewById(R.id.btnSave)
//        btnCancel = findViewById(R.id.btnCancel)
//        progressBar = findViewById(R.id.progressBar)
//    }
//
//    private fun loadCurrentData() {
//        val user = auth.currentUser ?: return
//
//        // Hiển thị tên và email người dùng
//        etDisplayName.setText(user.displayName ?: "")
//        etEmail.setText(user.email ?: "—")
//
//        // Không cho phép sửa email
//        etEmail.isEnabled = false
//
//        // Avatar
//        val url = user.photoUrl?.toString()
//        if (!url.isNullOrBlank()) {
//            Glide.with(this)
//                .load(url)
//                .placeholder(R.drawable.ic_person_48)
//                .into(imgAvatar)
//        } else {
//            imgAvatar.setImageResource(R.drawable.ic_person_48)
//        }
//    }
//
//
//    private fun bindActions() {
//        btnChangeAvatar.setOnClickListener { pickImage.launch("image/*") }
//        imgAvatar.setOnClickListener { pickImage.launch("image/*") }
//
//        btnSave.setOnClickListener { saveProfile() }
//        btnCancel.setOnClickListener { finish() }
//    }
//
//    /** Upload ảnh lên Cloudinary và lưu secure_url vào uploadedAvatarUrl */
//    private fun uploadAvatarToCloudinary(uri: Uri) {
//        setLoading(true)
//        Snackbar.make(findViewById(R.id.root), "Đang tải ảnh lên Cloudinary…", Snackbar.LENGTH_SHORT).show()
//
//        Thread {
//            try {
//                // Có thể truyền folder để quản lý ảnh gọn gàng
//                val url = CloudinaryUploader.uploadImage(this, uri, folder = "app/avatars")
//                uploadedAvatarUrl = url
//                runOnUiThread {
//                    // Hiển thị ảnh từ URL Cloudinary
//                    Glide.with(this).load(url).placeholder(R.drawable.ic_person_48).into(imgAvatar)
//                    setLoading(false)
//                    Snackbar.make(findViewById(R.id.root), "Tải ảnh thành công", Snackbar.LENGTH_SHORT).show()
//                }
//            } catch (e: Exception) {
//                runOnUiThread {
//                    setLoading(false)
//                    Snackbar.make(findViewById(R.id.root), "Upload lỗi: ${e.message}", Snackbar.LENGTH_LONG).show()
//                }
//            }
//        }.start()
//    }
//
//    private fun saveProfile() {
//        val newName = etDisplayName.text?.toString()?.trim().orEmpty()
//        if (newName.isBlank()) {
//            etDisplayName.error = "Vui lòng nhập tên hiển thị"
//            return
//        }
//
//        val user = auth.currentUser ?: return
//        setLoading(true)
//
//        val profileReq = UserProfileChangeRequest.Builder()
//            .setDisplayName(newName)
//            .apply { uploadedAvatarUrl?.let { setPhotoUri(Uri.parse(it)) } }
//            .build()
//
//        user.updateProfile(profileReq)
//            .addOnSuccessListener {
//                // (Tuỳ chọn) lưu vào Firestore
//                val data = mutableMapOf<String, Any>("displayName" to newName)
//                uploadedAvatarUrl?.let { data["photoUrl"] = it }
//
//                db.collection("users").document(user.uid)
//                    .set(data, com.google.firebase.firestore.SetOptions.merge())
//                    .addOnCompleteListener {
//                        setLoading(false)
//                        Snackbar.make(findViewById(R.id.root), "Cập nhật hồ sơ thành công", Snackbar.LENGTH_SHORT).show()
//                        finish()
//                    }
//            }
//            .addOnFailureListener { e ->
//                setLoading(false)
//                Snackbar.make(findViewById(R.id.root), "Lỗi: ${e.message}", Snackbar.LENGTH_LONG).show()
//            }
//    }
//
//    private fun setLoading(loading: Boolean) {
//        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
//        btnSave.isEnabled = !loading
//        btnCancel.isEnabled = !loading
//        btnChangeAvatar.isEnabled = !loading
//        etDisplayName.isEnabled = !loading
//    }
//}
//


package com.example.myapplication

import android.net.Uri
import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.ProgressBar
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imgAvatar: ShapeableImageView
    private lateinit var btnChangeAvatar: MaterialButton
    private lateinit var etDisplayName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton
    private lateinit var progressBar: ProgressBar

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db by lazy { FirebaseFirestore.getInstance() }

    private var uploadedAvatarUrl: String? = null
    private var isUploading = false // Thêm biến này

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            Glide.with(this).load(uri).placeholder(R.drawable.ic_person_48).into(imgAvatar)
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            uploadAvatarToCloudinary(uri)
        } else {
            Snackbar.make(findViewById(R.id.root), getString(R.string.err_no_image_selected), Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)
        bindViews()
        loadCurrentData()
        bindActions()
    }

    private fun bindViews() {
        imgAvatar = findViewById(R.id.imgAvatar)
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar)
        etDisplayName = findViewById(R.id.etDisplayName)
        etEmail = findViewById(R.id.etEmail)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun loadCurrentData() {
        val user = auth.currentUser ?: return
        etDisplayName.setText(user.displayName ?: "")
        etEmail.setText(user.email ?: "—")
        etEmail.isEnabled = false

        val url = user.photoUrl?.toString()
        if (!url.isNullOrBlank()) {
            Glide.with(this).load(url).placeholder(R.drawable.ic_person_48).into(imgAvatar)
        } else {
            imgAvatar.setImageResource(R.drawable.ic_person_48)
        }
    }

    private fun bindActions() {
        btnChangeAvatar.setOnClickListener {
            if (!isUploading) {
                pickImage.launch("image/*")
            }
        }
        imgAvatar.setOnClickListener {
            if (!isUploading) {
                pickImage.launch("image/*")
            }
        }
        btnSave.setOnClickListener { saveProfile() }
        btnCancel.setOnClickListener { finish() }
    }

    /** Upload ảnh lên Cloudinary và lưu secure_url vào uploadedAvatarUrl */
    private fun uploadAvatarToCloudinary(uri: Uri) {
        if (isUploading) return

        isUploading = true
        setLoading(true)

        Log.d("EditProfile", "Starting upload... URI: $uri")
        Snackbar.make(findViewById(R.id.root), getString(R.string.msg_uploading_image), Snackbar.LENGTH_SHORT).show()

        // Kiểm tra cấu hình trước
        if (!CloudinaryUploader.testConfiguration()) {
            Log.e("EditProfile", "Cloudinary configuration is invalid")
            runOnUiThread {
                isUploading = false
                setLoading(false)
                Snackbar.make(
                    findViewById(R.id.root),
                    "Lỗi cấu hình Cloudinary. Vui lòng kiểm tra lại.",
                    Snackbar.LENGTH_LONG // Sửa LONG thành LENGTH_LONG
                ).show()
            }
            return
        }

        CloudinaryUploader.uploadImageAsync(this, uri, "app/avatars") { url ->
            runOnUiThread {
                isUploading = false
                setLoading(false)

                if (url != null) {
                    Log.d("EditProfile", "Upload success: $url")
                    uploadedAvatarUrl = url
                    // Load ảnh từ URL mới
                    Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.ic_person_48)
                        .error(R.drawable.ic_person_48)
                        .into(imgAvatar)
                    Snackbar.make(findViewById(R.id.root), getString(R.string.msg_upload_success), Snackbar.LENGTH_SHORT).show()
                } else {
                    Log.e("EditProfile", "Upload failed")
                    // Khôi phục ảnh cũ nếu upload thất bại
                    loadCurrentData()
                    Snackbar.make(
                        findViewById(R.id.root),
                        getString(R.string.err_upload_failed, "Không thể kết nối đến Cloudinary"),
                        Snackbar.LENGTH_LONG // Sửa LONG thành LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun saveProfile() {
        val newName = etDisplayName.text?.toString()?.trim().orEmpty()
        if (newName.isBlank()) {
            etDisplayName.error = getString(R.string.err_display_name_required)
            return
        }

        val user = auth.currentUser ?: return
        setLoading(true)

        val profileReq = UserProfileChangeRequest.Builder()
            .setDisplayName(newName)
            .apply { uploadedAvatarUrl?.let { setPhotoUri(Uri.parse(it)) } }
            .build()

        user.updateProfile(profileReq)
            .addOnSuccessListener {
                val data = mutableMapOf<String, Any>("displayName" to newName)
                uploadedAvatarUrl?.let { data["photoUrl"] = it }

                db.collection("users").document(user.uid)
                    .set(data, com.google.firebase.firestore.SetOptions.merge())
                    .addOnCompleteListener {
                        setLoading(false)
                        Snackbar.make(findViewById(R.id.root), getString(R.string.msg_profile_updated), Snackbar.LENGTH_SHORT).show()
                        finish()
                    }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Snackbar.make(findViewById(R.id.root), getString(R.string.err_generic, e.message ?: ""), Snackbar.LENGTH_LONG).show()
            }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnSave.isEnabled = !loading
        btnCancel.isEnabled = !loading
        btnChangeAvatar.isEnabled = !loading
        etDisplayName.isEnabled = !loading

        // Cập nhật text nút Save khi loading
        if (loading) {
            btnSave.text = getString(R.string.saving)
        } else {
            btnSave.text = getString(R.string.save)
        }
    }
}