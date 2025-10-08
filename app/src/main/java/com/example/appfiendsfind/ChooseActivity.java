package com.example.appfiendsfind;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChooseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            goToLoginActivity();
            return;
        }

        loadUserProfile();
        setupClickListeners(); // โค้ดในเมธอดนี้จะถูกแก้ไข

        binding.btnActivities.setSelected(true);
    }

    private void loadUserProfile() {
        // (ส่วนนี้ถูกต้องอยู่แล้ว ไม่มีการเปลี่ยนแปลง)
        String userId = mAuth.getCurrentUser().getUid();
        mDatabase.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    User user = dataSnapshot.getValue(User.class);
                    if (user == null) return;
                    binding.tvNickname.setText(user.getNickname());
                    binding.tvAge.setText("อายุ: " + user.getAge());
                    String statusText;
                    if ("Student".equals(user.getStatus())) {
                        statusText = "สถานะ: " + user.getMajor();
                    } else if ("General Public".equals(user.getStatus())) {
                        statusText = "สถานะ: " + user.getOccupation();
                    } else {
                        statusText = "สถานะ: ไม่ระบุ";
                    }
                    binding.tvMajorOccupation.setText(statusText);
                    Glide.with(ChooseActivity.this)
                            .load(user.getImageUri())
                            .circleCrop()
                            .placeholder(R.drawable.baseline_account_circle_24)
                            .into(binding.imgProfile);
                } else {
                    Toast.makeText(ChooseActivity.this, "ไม่พบข้อมูลโปรไฟล์", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ChooseActivity.this, "ไม่สามารถโหลดข้อมูลโปรไฟล์ได้: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // vvvvvvvvvv นี่คือเมธอดที่แก้ไขให้สมบูรณ์ vvvvvvvvvvvv
    private void setupClickListeners() {
        // ปุ่ม Bottom bar (เหมือนเดิม)
        binding.btnHome.setOnClickListener(v -> finish());
        binding.btnActivities.setOnClickListener(v -> {});
        binding.btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(ChooseActivity.this, EditProfileActivity.class));
        });

        // --- แก้ไขการคลิกการ์ดทั้งหมด ---

        // 1. การ์ดศูนย์กีฬาในร่ม 1: เปิดหน้า StadiumActivity1
        binding.cardStadium1.setOnClickListener(v -> {
            // เปิดใช้งานการไปหน้า StadiumActivity1
            startActivity(new Intent(ChooseActivity.this, StadiumActivity1.class));
        });

        // 2. การ์ดอื่นๆ: ยังคงแสดง Toast ไว้ก่อน เพราะเรายังไม่ได้สร้างหน้าสำหรับสนามเหล่านี้
        binding.cardStadium2.setOnClickListener(v -> {
            startActivity(new Intent(ChooseActivity.this, StadiumActivity2.class));
        });

        binding.cardStadiumBlack.setOnClickListener(v -> {
            startActivity(new Intent(ChooseActivity.this, StadiumActivityBlack.class));
        });

        binding.cardStadiumSun.setOnClickListener(v -> {
            startActivity(new Intent(ChooseActivity.this, StadiumActivitySun.class));
        });
    }
    // ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^

    private void goToLoginActivity() {
        // (ส่วนนี้ถูกต้องอยู่แล้ว ไม่มีการเปลี่ยนแปลง)
        Toast.makeText(this, "เซสชันหมดอายุ กรุณาเข้าสู่ระบบอีกครั้ง", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(ChooseActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
