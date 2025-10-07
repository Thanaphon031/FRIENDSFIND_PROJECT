package com.example.appfiendsfind;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.appfiendsfind.databinding.ActivityChooseBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ChooseActivity extends AppCompatActivity {

    private ActivityChooseBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    // 1. สร้าง Launcher เพื่อรอรับข้อมูลกลับมาจากหน้า Stadiums
    private final ActivityResultLauncher<Intent> stadiumActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // ตรวจสอบว่าผลลัพธ์ที่ได้กลับมานั้นสมบูรณ์
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    // เมื่อได้ข้อมูลจากหน้า Stadium แล้ว ให้ส่งข้อมูลนั้นกลับไปให้ HomeActivity ทันที
                    Intent resultData = result.getData();
                    setResult(Activity.RESULT_OK, resultData);
                    finish(); // ปิดหน้า ChooseActivity เพื่อกลับไปที่ HomeActivity
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityChooseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // ตรวจสอบสถานะการล็อกอิน ถ้ายังไม่ล็อกอิน ให้ไปหน้า Login
        if (mAuth.getCurrentUser() == null) {
            goToLoginActivity();
            return;
        }

        loadUserProfile();
        setupClickListeners();

        // ตั้งค่าให้ปุ่ม "กิจกรรม" ถูกเลือกเป็นค่าเริ่มต้น
        binding.btnActivities.setSelected(true);
    }

    private void loadUserProfile() {
        String userId = mAuth.getCurrentUser().getUid();
        mDatabase.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String nickname = dataSnapshot.child("nickname").getValue(String.class);
                    String age = dataSnapshot.child("age").getValue(String.class);
                    String status = dataSnapshot.child("status").getValue(String.class);
                    String imageUriString = dataSnapshot.child("imageUri").getValue(String.class);

                    binding.tvNickname.setText(nickname != null ? nickname : "N/A");
                    binding.tvAge.setText("Age: " + (age != null ? age : "N/A"));

                    if ("Student".equals(status)){
                        String major = dataSnapshot.child("major").getValue(String.class);
                        binding.tvMajorOccupation.setText(major != null && !major.isEmpty() ? "Major: " + major : "Status: Student");
                    } else if ("General Public".equals(status)){
                        String occupation = dataSnapshot.child("occupation").getValue(String.class);
                        binding.tvMajorOccupation.setText(occupation != null && !occupation.isEmpty() ? "Occupation: " + occupation : "Status: General Public");
                    } else {
                        binding.tvMajorOccupation.setText(status != null ? status : "N/A");
                    }

                    if (imageUriString != null && !imageUriString.isEmpty()) {
                        Glide.with(ChooseActivity.this)
                                .load(imageUriString)
                                .placeholder(R.drawable.baseline_account_circle_24)
                                .error(R.drawable.baseline_account_circle_24)
                                .into(binding.imgProfile);
                    } else {
                        binding.imgProfile.setImageResource(R.drawable.baseline_account_circle_24);
                    }

                } else {
                    Toast.makeText(ChooseActivity.this, "ไม่พบข้อมูลโปรไฟล์", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ChooseActivity.this, "ไม่สามารถเชื่อมต่อฐานข้อมูลได้", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        // ปุ่ม Bottom Bar
        binding.btnHome.setOnClickListener(v -> {
            finish(); // ปิดหน้านี้เพื่อกลับไปหน้า Home เฉยๆ
        });

        binding.btnActivities.setOnClickListener(v -> {
            // ไม่ต้องทำอะไร
        });

        binding.btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        // 2. ******** จุดที่แก้ไข ********
        // เปลี่ยนจากการเปิด Activity ธรรมดาเป็นการใช้ Launcher
        binding.cardStadium1.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, StadiumActivity1.class);
            stadiumActivityLauncher.launch(intent);
        });

        binding.cardStadium2.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, StadiumActivity2.class);
            stadiumActivityLauncher.launch(intent);
        });

        binding.cardStadiumBlack.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, StadiumActivityBlack.class);
            stadiumActivityLauncher.launch(intent);
        });

        binding.cardStadiumSun.setOnClickListener(v -> {
            Intent intent = new Intent(ChooseActivity.this, StadiumActivitySun.class);
            stadiumActivityLauncher.launch(intent);
        });
    }

    private void goToLoginActivity() {
        Toast.makeText(this, "เซสชันหมดอายุ กรุณาเข้าสู่ระบบอีกครั้ง", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(ChooseActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
