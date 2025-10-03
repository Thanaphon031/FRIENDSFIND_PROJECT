package com.example.appfiendsfind;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appfiendsfind.databinding.ActivityHomeBinding;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        // รับ email ที่ส่งมาจากหน้าก่อนหน้า
        Intent intent = getIntent();
        String currentUserEmail = intent.getStringExtra("USER_EMAIL");

        // ตรวจสอบว่ามี email ที่ส่งมาหรือไม่
        if (currentUserEmail != null && !currentUserEmail.isEmpty()) {
            loadUserProfile(currentUserEmail);
        } else {
            // กรณีไม่ได้รับ email
            Toast.makeText(this, "เกิดข้อผิดพลาด: ไม่พบข้อมูลผู้ใช้", Toast.LENGTH_LONG).show();
            Intent loginIntent = new Intent(this, LoginActivity.class);
            startActivity(loginIntent);
            finish();
        }

        // --- Listeners ของสนามต่างๆ ---
        binding.imgStadium1.setOnClickListener(v -> {
            Intent stadium1Act = new Intent(HomeActivity.this, StadiumActivity1.class);
            startActivity(stadium1Act);
        });

        binding.imgStadium2.setOnClickListener(v -> {
            Intent stadium2Act = new Intent(HomeActivity.this, StadiumActivity2.class);
            startActivity(stadium2Act);
        });

        binding.imgStadiumBlack.setOnClickListener(v -> {
            Intent stadiumBlackAct = new Intent(HomeActivity.this, StadiumActivityBlack.class);
            startActivity(stadiumBlackAct);
        });

        binding.imgStadiumSun.setOnClickListener(v -> {
            Intent stadiumSunAct = new Intent(HomeActivity.this, StadiumActivitySun.class);
            startActivity(stadiumSunAct);
        });
    }

    /**
     * เมธอดสำหรับดึงข้อมูลโปรไฟล์จากฐานข้อมูลและนำมาแสดงผลบน UI
     * @param email อีเมลของผู้ใช้ที่ต้องการดึงข้อมูล
     */
    @SuppressLint("Range")
    private void loadUserProfile(String email) {
        Cursor cursor = databaseHelper.getProfileData(email);

        if (cursor != null && cursor.moveToFirst()) {
            // 1. ดึงข้อมูลทั้งหมดจาก Cursor
            String nickname = cursor.getString(cursor.getColumnIndex("nickname"));
            String imageUriString = cursor.getString(cursor.getColumnIndex("image_uri"));

            // 2. ใช้ findViewById เพื่อหา TextView และ ImageView โดยตรงจาก ID
            TextView profileUsernameTextView = findViewById(R.id.profileUsername);
            ImageView profileImageView = findViewById(R.id.imgProfile);

            // 3. ตรวจสอบว่าหา View เจอหรือไม่
            if (profileUsernameTextView != null && profileImageView != null) {
                // 4. นำข้อมูลไปใส่ใน UI
                profileUsernameTextView.setText(nickname);

                // ตรวจสอบและแสดงรูปโปรไฟล์
                if (imageUriString != null && !imageUriString.isEmpty()) {
                    Uri imageUri = Uri.parse(imageUriString);
                    profileImageView.setImageURI(imageUri);
                } else {
                    // ถ้ารูปเป็นค่าว่าง ให้ใช้รูป default
                    profileImageView.setImageResource(R.drawable.baseline_account_circle_24);
                }
            } else {
                Toast.makeText(this, "Error: ไม่พบ View ของโปรไฟล์ใน Layout", Toast.LENGTH_SHORT).show();
            }

            // 5. ปิด Cursor **หลังจาก** ใช้งานข้อมูลเสร็จแล้วทั้งหมด
            cursor.close();

        } else {
            // กรณีที่หาโปรไฟล์ไม่เจอ
            Toast.makeText(this, "ไม่สามารถดึงข้อมูลโปรไฟล์ได้", Toast.LENGTH_LONG).show();
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
