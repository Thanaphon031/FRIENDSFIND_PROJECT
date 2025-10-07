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
import com.example.appfiendsfind.databinding.ActivityHomeBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding; // ใช้ Binding แทนการประกาศ View ทีละตัว

    // 1. ประกาศตัวแปร Firebase
    private FirebaseAuth mAuth;
    private DatabaseReference userDatabaseRef;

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

        // 3. Khởi tạo Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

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

    @Override
    protected void onResume() {
        super.onResume();
        // โหลดข้อมูลโปรไฟล์ใหม่ทุกครั้งที่กลับมาหน้านี้
        // เพื่อให้แน่ใจว่าข้อมูลเป็นปัจจุบันเสมอ
        if (mAuth.getCurrentUser() != null) {
            loadUserProfile();
        }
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
                    String age = snapshot.child("age").getValue(String.class);
                    String status = snapshot.child("status").getValue(String.class);
                    String imageUriString = snapshot.child("imageUri").getValue(String.class);

                    binding.tvNickname.setText(nickname != null ? nickname : "N/A");
                    binding.tvAge.setText("Age: " + (age != null ? age : "N/A"));

                    // ตรวจสอบสถานะและตั้งค่าข้อความสำหรับ Major/Occupartion
                    if ("Student".equals(status)){
                        String major = snapshot.child("major").getValue(String.class);
                        // ถ้า major ไม่ใช่ null ให้แสดง major , ถ้าเป็น null ให้แสดงคำว่า "Student" แทน
                        binding.tvMajorOccupation.setText(major != null && !major.isEmpty() ? "Major: " + major : "Status: Student");
                    } else if ("General Public".equals(status)){
                        String occupation = snapshot.child("occupation").getValue(String.class);
                        // ถ้า occupation ไม่ใช่ null ให้แสดง occupation , ถ้าเป็น null ให้แสดงคำว่า "General Public" แทน
                        binding.tvMajorOccupation.setText(occupation != null && !occupation.isEmpty() ? "Occupation: " + occupation : "Status: General Public");
                    } else {
                        // กรณีอื่นๆ
                        binding.tvMajorOccupation.setText(status != null ? status : "N/A");
                    }

                    // --- แสดงผลรูปโปรไฟล์ด้วย Glide (จุดที่แก้ไข) ---
                    // **เปลี่ยนจาก profileImageView เป็น binding.imgProfile**
                    Glide.with(HomeActivity.this)
                            .load(imageUriString)
                            .placeholder(R.drawable.baseline_account_circle_24)
                            .error(R.drawable.baseline_account_circle_24)
                            .into(binding.imgProfile); // <-- ใช้ binding เพื่อเข้าถึง ImageView ที่ถูกต้อง

                } else {
                    // ไม่พบข้อมูลผู้ใช้ใน Realtime Database (กรณีร้ายแรง)
                    // ส่งไปหน้าสร้างโปรไฟล์
                    Toast.makeText(HomeActivity.this, "ไม่พบข้อมูลโปรไฟล์ของคุณ", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(HomeActivity.this, CreateProfileActivity.class));
                    finish();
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
        binding.imgStadium1.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivity1.class)));
        binding.imgStadium2.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivity2.class)));
        binding.imgStadiumBlack.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivityBlack.class)));
        binding.imgStadiumSun.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, StadiumActivitySun.class)));

        // ตั้งค่า Listener สำหรับปุ่มเมนูด้านล่าง
        binding.btnHome.setOnClickListener(v -> {
            // ไม่ต้องทำอะไร เพราะอยู่ในหน้าหลักแล้ว
        });

        binding.btnProfile.setOnClickListener(v -> {
            // เปลี่ยนเป็นหน้า EditProfileActivity เมื่อกดปุ่มแก้ไขโปรไฟล์
            Intent editProAct = new Intent(HomeActivity.this, EditProfileActivity.class);
            startActivity(editProAct);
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
