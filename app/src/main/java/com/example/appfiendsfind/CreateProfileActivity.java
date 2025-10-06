package com.example.appfiendsfind;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appfiendsfind.databinding.ActivityCreateProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CreateProfileActivity extends AppCompatActivity {

    // API Key ของคุณที่ใส่ไว้ถูกต้องแล้ว
    private static final String IMGBB_API_KEY = "e42cacd8b5e4e62de99a22a333a2abee";

    private ActivityCreateProfileBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference userDatabaseRef;
    private Uri imageUri;

    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    imageUri = result.getData().getData();
                    binding.profileImage.setImageURI(imageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            goToLogin();
            return;
        }

        userDatabaseRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        setupListeners();
    }

    private void setupListeners() {
        binding.profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            activityResultLauncher.launch(intent);
        });

        binding.statusRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.student_button) {
                binding.majorLayout.setVisibility(View.VISIBLE);
                binding.occupationLayout.setVisibility(View.GONE);
                binding.occupationLabel.setText("");
            } else if (checkedId == R.id.generalpublic_button) {
                binding.majorLayout.setVisibility(View.GONE);
                binding.occupationLayout.setVisibility(View.VISIBLE);
                binding.majorLabel.setText("");
            }
        });

        binding.createButton.setOnClickListener(v -> validateAndSaveProfile());
    }

    private void validateAndSaveProfile() {
        String nickname = binding.nicknameLabel.getText().toString().trim();
        String age = binding.ageLabel.getText().toString().trim();

        if (nickname.isEmpty() || age.isEmpty() || binding.genderRadioGroup.getCheckedRadioButtonId() == -1 || binding.statusRadioGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "กรุณากรอกข้อมูลที่จำเป็นให้ครบถ้วน", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.createButton.setEnabled(false);
        Toast.makeText(this, "กำลังบันทึกข้อมูล...", Toast.LENGTH_SHORT).show();

        if (imageUri != null) {
            // ถ้ามีรูป ให้เรียกอัปโหลดไปที่ ImgBB
            uploadToImgBB(imageUri);
        } else {
            // ไม่มีรูป ก็บันทึกข้อมูลเลย
            saveProfileData(null);
        }
    }

    // =================================================================================
    // ===== จุดที่แก้ไขใหม่ทั้งหมดอยู่ตรงนี้ (เมธอด uploadToImgBB และ getBytesFromUri) =====
    // =================================================================================

    /**
     * อัปโหลดรูปภาพไปยัง ImgBB โดยใช้วิธีที่ถูกต้องสำหรับ Android ทุกเวอร์ชัน
     * @param uri Uri ของรูปภาพที่ผู้ใช้เลือก
     */
    private void uploadToImgBB(Uri uri) {
        try {
            // 1. อ่านข้อมูลรูปภาพ (byte array) โดยตรงจาก Uri ไม่ต้องหา Path จริง
            byte[] imageData = getBytesFromUri(uri);
            if (imageData == null) {
                throw new IOException("ไม่สามารถอ่านข้อมูลรูปภาพได้");
            }

            // 2. สร้าง RequestBody จาก byte array ที่อ่านมาได้
            RequestBody imageRequestBody = RequestBody.create(imageData, MediaType.parse("image/jpeg"));

            // 3. สร้าง Multipart Body เพื่อส่งไฟล์ไปยัง API
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("key", IMGBB_API_KEY)
                    .addFormDataPart("image", "image.jpg", imageRequestBody) // ส่งข้อมูลรูปภาพโดยตรง
                    .build();

            // 4. สร้าง Request และส่งไปที่ Server
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload")
                    .post(requestBody)
                    .build();

            // 5. จัดการผลลัพธ์ที่ได้จาก Server
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> {
                        Toast.makeText(CreateProfileActivity.this, "อัปโหลดรูปภาพล้มเหลว: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        binding.createButton.setEnabled(true);
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    final String responseBody = response.body().string();
                    if (response.isSuccessful()) {
                        try {
                            JSONObject json = new JSONObject(responseBody);
                            // เช็คว่า API ส่งผลสำเร็จกลับมาจริงๆ
                            if (json.getBoolean("success")) {
                                String imageUrl = json.getJSONObject("data").getString("url");
                                runOnUiThread(() -> saveProfileData(imageUrl));
                            } else {
                                // กรณี API key ผิด หรือมีปัญหาอื่นๆ จากฝั่ง ImgBB
                                String errorMessage = json.getJSONObject("error").getString("message");
                                runOnUiThread(() -> {
                                    Toast.makeText(CreateProfileActivity.this, "ImgBB Error: " + errorMessage, Toast.LENGTH_LONG).show();
                                    binding.createButton.setEnabled(true);
                                });
                            }
                        } catch (JSONException e) {
                            runOnUiThread(() -> {
                                Toast.makeText(CreateProfileActivity.this, "เกิดข้อผิดพลาดในการอ่านข้อมูลรูปภาพ", Toast.LENGTH_LONG).show();
                                binding.createButton.setEnabled(true);
                            });
                        }
                    } else {
                        // กรณี Server Error (เช่น 404, 500)
                        runOnUiThread(() -> {
                            Toast.makeText(CreateProfileActivity.this, "อัปโหลดรูปภาพไม่สำเร็จ (Server Error: " + response.code() + ")", Toast.LENGTH_LONG).show();
                            binding.createButton.setEnabled(true);
                        });
                    }
                }
            });

        } catch (IOException e) {
            // ดักจับ Error จากการอ่านไฟล์ (เช่น ไม่มี Permission)
            runOnUiThread(() -> {
                Toast.makeText(CreateProfileActivity.this, "เกิดข้อผิดพลาดในการเข้าถึงไฟล์: " + e.getMessage(), Toast.LENGTH_LONG).show();
                binding.createButton.setEnabled(true);
            });
        }
    }

    /**
     * เมธอดเสริมสำหรับแปลง Uri เป็น byte array โดยตรง (วิธีที่ถูกต้องและทันสมัย)
     * @param uri Uri ของไฟล์
     * @return ข้อมูลไฟล์ในรูปแบบ byte array
     * @throws IOException หากไม่สามารถเปิดหรืออ่านไฟล์ได้
     */
    private byte[] getBytesFromUri(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }


    // =================================================================================
    // ===== โค้ดส่วนที่เหลือเหมือนเดิมทุกอย่าง ไม่ต้องแก้ไข =====
    // =================================================================================

    private void saveProfileData(String imageUrl) {
        String nickname = binding.nicknameLabel.getText().toString().trim();
        String age = binding.ageLabel.getText().toString().trim();
        RadioButton selectedGender = findViewById(binding.genderRadioGroup.getCheckedRadioButtonId());
        String gender = selectedGender.getText().toString();
        RadioButton selectedStatus = findViewById(binding.statusRadioGroup.getCheckedRadioButtonId());
        String status = selectedStatus.getText().toString();
        String major = binding.majorLabel.getText().toString().trim();
        String occupation = binding.occupationLabel.getText().toString().trim();

        Map<String, Object> profileUpdates = new HashMap<>();
        profileUpdates.put("nickname", nickname);
        profileUpdates.put("age", age);
        profileUpdates.put("gender", gender);
        profileUpdates.put("status", status);

        if (imageUrl != null) {
            profileUpdates.put("imageUri", imageUrl);
        }

        if (status.equals("Student") && !major.isEmpty()) {
            profileUpdates.put("major", major);
        } else if (status.equals("General Public") && !occupation.isEmpty()) {
            profileUpdates.put("occupation", occupation);
        }

        userDatabaseRef.updateChildren(profileUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "สร้างโปรไฟล์สำเร็จ!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "บันทึกข้อมูลล้มเหลว: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                binding.createButton.setEnabled(true);
            }
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
