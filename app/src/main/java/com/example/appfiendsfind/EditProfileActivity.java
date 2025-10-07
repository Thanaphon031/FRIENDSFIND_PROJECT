package com.example.appfiendsfind;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.appfiendsfind.databinding.ActivityEditProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    private Uri selectedImageUri;
    private String currentImageUrl;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    Glide.with(this).load(selectedImageUri).circleCrop().into(binding.imgProfile);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());

        loadCurrentProfileData();

        binding.imgProfile.setOnClickListener(v -> openImagePicker()); // ปุ่มเปลี่ยนรูป
        binding.btnSaveChanges.setOnClickListener(v -> saveProfileChanges()); // ปุ่มบันทึก
        binding.btnBack.setOnClickListener(view -> onBackPressed()); // ปุ่มย้อนกลับ
        binding.btnLogout.setOnClickListener(v -> logoutUser()); // ปุ่ม Logout
    }

    private void loadCurrentProfileData() {
        setLoading(true);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    binding.etNickname.setText(snapshot.child("nickname").getValue(String.class));
                    binding.etAge.setText(snapshot.child("age").getValue(String.class));

                    String gender = snapshot.child("gender").getValue(String.class);
                    if ("Male".equals(gender)) {
                        binding.rbMale.setChecked(true);
                    } else if ("Female".equals(gender)) {
                        binding.rbFemale.setChecked(true);
                    }

                    String status = snapshot.child("status").getValue(String.class);
                    binding.tvStatus.setText(status);

                    if ("Student".equals(status)) {
                        binding.etMajor.setVisibility(View.VISIBLE);
                        binding.etOccupation.setVisibility(View.GONE);
                        binding.etMajor.setText(snapshot.child("major").getValue(String.class));
                    } else if ("General Public".equals(status)) {
                        binding.etMajor.setVisibility(View.GONE);
                        binding.etOccupation.setVisibility(View.VISIBLE);
                        binding.etOccupation.setText(snapshot.child("occupation").getValue(String.class));
                    } else {
                        binding.etMajor.setVisibility(View.GONE);
                        binding.etOccupation.setVisibility(View.GONE);
                    }

                    currentImageUrl = snapshot.child("imageUri").getValue(String.class);
                    if (currentImageUrl != null && !currentImageUrl.isEmpty()) {
                        Glide.with(EditProfileActivity.this)
                                .load(currentImageUrl)
                                .circleCrop()
                                .placeholder(R.drawable.baseline_account_circle_24)
                                .into(binding.imgProfile);
                    }
                }
                setLoading(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProfileActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
                setLoading(false);
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProfileChanges() {
        if (selectedImageUri != null) {
            uploadImageToImgBB(selectedImageUri);
        } else {
            updateProfileData(currentImageUrl);
        }
    }

    // ==================== โค้ดส่วนที่แก้ไข ====================
    /**
     * อัปโหลดรูปภาพไปที่ ImgBB
     */
    private void uploadImageToImgBB(Uri imageUri) {
        setLoading(true);
        try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
            if (inputStream == null) {
                Toast.makeText(this, "Cannot open image file", Toast.LENGTH_SHORT).show();
                setLoading(false);
                return;
            }

            // ใช้วิธีที่เสถียรกว่าในการอ่านข้อมูลรูปภาพ
            byte[] imageData = getBytes(inputStream);
            String base64Image = Base64.encodeToString(imageData, Base64.DEFAULT);

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new FormBody.Builder()
                    .add("key", "e42cacd8b5e4e62de99a22a333a2abee") // **สำคัญ:** ถ้ายังเจอปัญหา ให้เปลี่ยนเป็น API Key ของคุณเอง
                    .add("image", base64Image)
                    .build();

            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload")
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> {
                        Toast.makeText(EditProfileActivity.this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        setLoading(false);
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if (response.isSuccessful()) {
                        try {
                            String responseBody = Objects.requireNonNull(response.body()).string();
                            JSONObject json = new JSONObject(responseBody);
                            String imageUrl = json.getJSONObject("data").getString("url");
                            runOnUiThread(() -> updateProfileData(imageUrl));
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                Toast.makeText(EditProfileActivity.this, "Failed to parse image URL.", Toast.LENGTH_SHORT).show();
                                setLoading(false);
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(EditProfileActivity.this, "Image upload failed: " + response.message(), Toast.LENGTH_LONG).show();
                            setLoading(false);
                        });
                    }
                }
            });

        } catch (IOException e) {
            Toast.makeText(this, "Failed to read image file.", Toast.LENGTH_SHORT).show();
            setLoading(false);
        }
    }

    /**
     * เมธอดใหม่สำหรับอ่าน InputStream ทั้งหมดมาเก็บใน byte array
     */
    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    private void updateProfileData(String imageUrl) {
        setLoading(true);
        String nickname = binding.etNickname.getText().toString().trim();
        String age = binding.etAge.getText().toString().trim();
        RadioButton selectedGenderButton = findViewById(binding.rgGender.getCheckedRadioButtonId());
        String gender = selectedGenderButton != null ? selectedGenderButton.getText().toString() : "";

        if (nickname.isEmpty() || age.isEmpty() || gender.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            setLoading(false);
            return;
        }

        Map<String, Object> profileUpdates = new HashMap<>();
        profileUpdates.put("nickname", nickname);
        profileUpdates.put("age", age);
        profileUpdates.put("gender", gender);
        profileUpdates.put("imageUri", imageUrl);

        String currentStatus = binding.tvStatus.getText().toString();
        if ("Student".equals(currentStatus)) {
            profileUpdates.put("major", binding.etMajor.getText().toString().trim());
        } else if ("General Public".equals(currentStatus)) {
            profileUpdates.put("occupation", binding.etOccupation.getText().toString().trim());
        }

        userRef.updateChildren(profileUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditProfileActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
            }
            setLoading(false);
        });
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSaveChanges.setEnabled(!isLoading);
    }

    /**
     * ทำการ Logout ผู้ใช้ออกจากระบบ
     */
    private void logoutUser() {
        // Sign out จาก Firebase Authentication
        mAuth.signOut();

        // แสดงข้อความว่า Logout สำเร็จ
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // สร้าง Intent เพื่อกลับไปยังหน้า Login (MainActivity)
        Intent intent = new Intent(EditProfileActivity.this, MainActivity.class);

        // เคลียร์ Activity ทั้งหมดที่เคยเปิดมาก่อนหน้า
        // เพื่อป้องกันไม่ให้ผู้ใช้กด "Back" กลับมาได้หลัง Logout
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // เริ่ม Activity ใหม่
        startActivity(intent);

        // ปิดหน้าปัจจุบัน
        finish();
    }
}
