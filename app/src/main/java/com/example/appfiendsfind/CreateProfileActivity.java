package com.example.appfiendsfind;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appfiendsfind.databinding.ActivityCreateProfileBinding;

public class CreateProfileActivity extends AppCompatActivity {

    private ActivityCreateProfileBinding binding;
    private DatabaseHelper databaseHelper;
    private ActivityResultLauncher<Intent> activityResultLauncher;
    private Uri imageUri;
    private String currentUserEmail; // ตัวแปรสำหรับเก็บ Email ของผู้ใช้ปัจจุบัน

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseHelper = new DatabaseHelper(this);

        // 1. รับ Email ที่ส่งมาจาก LoginActivity (สำคัญมาก!)
        Intent intent = getIntent();
        currentUserEmail = intent.getStringExtra("USER_EMAIL");

        // จัดการกรณีฉุกเฉินที่ไม่ได้รับ email (เพื่อความปลอดภัย)
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            Toast.makeText(this, "เกิดข้อผิดพลาด: ไม่พบข้อมูลผู้ใช้", Toast.LENGTH_LONG).show();
            // กลับไปหน้า Login ถ้าไม่มี email
            Intent loginIntent = new Intent(this, LoginActivity.class);
            startActivity(loginIntent);
            finish(); // ปิดหน้านี้ไปเลย
            return;
        }

        // 2. ลงทะเบียน Launcher เพื่อรอรับผลจากการเลือกรูป
        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            imageUri = data.getData();
                            binding.profileImage.setImageURI(imageUri);
                        }
                    }
                }
        );

        // 3. ทำให้รูปโปรไฟล์ "คลิก" เพื่อเปิดแกลเลอรีได้
        binding.profileImage.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK);
            galleryIntent.setType("image/*");
            activityResultLauncher.launch(galleryIntent);
        });

        // 4. แสดง/ซ่อน Major และ Occupation
        binding.statusRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.student_button) {
                binding.majorLayout.setVisibility(View.VISIBLE);
                binding.occupationLayout.setVisibility(View.GONE);
            } else if (checkedId == R.id.generalpublic_button) {
                binding.majorLayout.setVisibility(View.GONE);
                binding.occupationLayout.setVisibility(View.VISIBLE);
            }
        });

        // 5. จัดการปุ่ม "Create"
        binding.createButton.setOnClickListener(v -> {
            // ดึงข้อมูลทั้งหมดจากฟอร์ม
            String nickname = binding.nicknameLabel.getText().toString();
            String age = binding.ageLabel.getText().toString();

            String gender = "";
            int selectedGenderId = binding.genderRadioGroup.getCheckedRadioButtonId();
            if (selectedGenderId != -1) {
                gender = ((RadioButton) findViewById(selectedGenderId)).getText().toString();
            }

            String status = "";
            String major = "";
            String occupation = "";
            int selectedStatusId = binding.statusRadioGroup.getCheckedRadioButtonId();
            if (selectedStatusId == R.id.student_button) {
                status = "Student";
                major = binding.majorLabel.getText().toString();
            } else if (selectedStatusId == R.id.generalpublic_button) {
                status = "General Public";
                occupation = binding.occupationLabel.getText().toString();
            }

            String imageUriString = (imageUri != null) ? imageUri.toString() : "";

            // ตรวจสอบข้อมูลเบื้องต้นว่ากรอกครบหรือไม่
            if (nickname.isEmpty() || age.isEmpty() || gender.isEmpty() || status.isEmpty()) {
                Toast.makeText(CreateProfileActivity.this, "กรุณากรอกข้อมูลที่จำเป็นให้ครบถ้วน", Toast.LENGTH_SHORT).show();
                return; // หยุดการทำงานถ้าข้อมูลไม่ครบ
            }

            // บันทึกข้อมูลลงฐานข้อมูลโดยใช้ currentUserEmail
            Boolean isSaved = databaseHelper.saveProfileData(
                    currentUserEmail, nickname, age, gender, status, major, occupation, imageUriString
            );

            if (isSaved) {
                Toast.makeText(CreateProfileActivity.this, "สร้างโปรไฟล์สำเร็จ!", Toast.LENGTH_SHORT).show();

                // ส่งต่อไปที่หน้า HomeActivity พร้อมแนบ Email
                Intent homeIntent = new Intent(getApplicationContext(), HomeActivity.class);
                homeIntent.putExtra("USER_EMAIL", currentUserEmail); // ส่ง email ต่อไปให้ Home
                startActivity(homeIntent);
                finish(); // ปิดหน้านี้ เพื่อไม่ให้ย้อนกลับมาได้
            } else {
                Toast.makeText(CreateProfileActivity.this, "สร้างโปรไฟล์ไม่สำเร็จ", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
