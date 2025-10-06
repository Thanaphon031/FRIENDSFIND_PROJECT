package com.example.appfiendsfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// เพิ่ม import ที่จำเป็น
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeActivity extends AppCompatActivity {

    // 1. ประกาศตัวแปร Firebase
    private FirebaseAuth mAuth;
    private DatabaseReference userDatabaseRef;

    // 2. ประกาศ View Components
    private TextView profileUsernameTextView;
    private ImageView profileImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 3. Khởi tạo Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // 4. ผูก View Components กับตัวแปร
        profileUsernameTextView = findViewById(R.id.profileUsername);
        profileImageView = findViewById(R.id.imgProfile);

        // 5. ตรวจสอบสถานะการล็อกอิน
        if (currentUser == null) {
            // ถ้าไม่มีใครล็อกอินอยู่ ให้ส่งกลับไปหน้า Login ทันที
            goToLoginActivity();
            return; // หยุดการทำงานของ onCreate ที่นี่
        }

        // 6. ถ้ามีผู้ใช้ล็อกอินอยู่ ให้ไปดึงข้อมูลโปรไฟล์
        userDatabaseRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        loadUserProfile();

        // 7. ตั้งค่า Listener ต่างๆ (ส่วนนี้เหมือนเดิม)
        setupClickListeners();
    }

    /**
     * เมธอดสำหรับดึงข้อมูลโปรไฟล์จาก Firebase Realtime Database
     */
    private void loadUserProfile() {
        userDatabaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // ดึงค่า nickname และ imageUri จาก snapshot
                    String nickname = snapshot.child("nickname").getValue(String.class);
                    String imageUriString = snapshot.child("imageUri").getValue(String.class);

                    // --- แสดงผลชื่อเล่น ---
                    if (nickname != null && !nickname.isEmpty()) {
                        profileUsernameTextView.setText(nickname);
                    } else {
                        // ถ้าไม่มี nickname (อาจจะยังไม่ได้สร้างโปรไฟล์) ให้แสดง Username แทน
                        String username = snapshot.child("username").getValue(String.class);
                        profileUsernameTextView.setText(username != null ? username : "User");
                    }

                    // --- แสดงผลรูปโปรไฟล์ด้วย Glide ---
                    if (imageUriString != null && !imageUriString.isEmpty()) {
                        Glide.with(HomeActivity.this) // Context
                                .load(imageUriString) // โหลดจาก URL
                                .circleCrop() // ทำให้รูปเป็นวงกลม (ถ้าต้องการ)
                                .placeholder(R.drawable.baseline_account_circle_24) // รูปพื้นฐานขณะโหลด
                                .error(R.drawable.baseline_account_circle_24) // รูปพื้นฐานถ้าโหลดไม่สำเร็จ
                                .into(profileImageView); // แสดงผลใน ImageView นี้
                    } else {
                        // ถ้าไม่มี URL รูปภาพ ให้แสดงรูปพื้นฐาน
                        profileImageView.setImageResource(R.drawable.baseline_account_circle_24);
                    }

                } else {
                    // ไม่พบข้อมูลผู้ใช้ใน Realtime Database (กรณีร้ายแรง)
                    Toast.makeText(HomeActivity.this, "ไม่พบข้อมูลโปรไฟล์ของคุณ", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // เกิดข้อผิดพลาดในการเชื่อมต่อ
                Toast.makeText(HomeActivity.this, "ไม่สามารถเชื่อมต่อฐานข้อมูลได้", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * เมธอดสำหรับตั้งค่าการคลิกปุ่มต่างๆ
     */
    private void setupClickListeners() {
        // ตั้งค่า Listener สำหรับคลิกที่รูปสนาม
        findViewById(R.id.imgStadium1).setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivity1.class)));
        findViewById(R.id.imgStadium2).setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivity2.class)));
        findViewById(R.id.imgStadiumBlack).setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivityBlack.class)));
        findViewById(R.id.imgStadiumSun).setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivitySun.class)));

        // ตั้งค่า Listener สำหรับปุ่มเมนูด้านล่าง
        findViewById(R.id.btnHome).setOnClickListener(v -> {
            // ไม่ต้องทำอะไร เพราะอยู่ในหน้าหลักแล้ว
        });

        findViewById(R.id.btnProfile).setOnClickListener(v -> {
            // ในอนาคตอาจจะสร้างหน้า ProfileActivity เพื่อให้แก้ไขข้อมูลได้
            Toast.makeText(HomeActivity.this, "ฟังก์ชันแก้ไขโปรไฟล์ยังไม่เปิดใช้งาน", Toast.LENGTH_SHORT).show();
        });

        // เพิ่ม Listener สำหรับปุ่ม Logout (ตัวอย่าง)
        // สมมติว่าคุณมีปุ่ม Logout ใน Layout
        // findViewById(R.id.btnLogout).setOnClickListener(v -> {
        //     mAuth.signOut();
        //     goToLoginActivity();
        // });
    }

    /**
     * เมธอดสำหรับไปหน้า Login และเคลียร์หน้าเก่าๆ ทิ้ง
     */
    private void goToLoginActivity() {
        Toast.makeText(this, "เซสชันหมดอายุ กรุณาเข้าสู่ระบบอีกครั้ง", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
