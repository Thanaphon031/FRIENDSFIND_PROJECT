package com.example.appfiendsfind;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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

    private ActivityHomeBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference userDatabaseRef;

    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String stadiumName = data.getStringExtra("SELECTED_STADIUM_NAME");
                    String fullActivityInfo = data.getStringExtra("SELECTED_ACTIVITY_NAME");
                    String stadiumImageName = data.getStringExtra("SELECTED_STADIUM_IMAGE_NAME");
                    displaySelectedActivity(stadiumName, fullActivityInfo, stadiumImageName);
                }
            }
    );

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

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            goToLoginActivity();
            return;
        }

        userDatabaseRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        loadUserProfile();
        setupClickListeners();
        binding.btnHome.setSelected(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAuth.getCurrentUser() != null) {
            loadUserProfile();
        }
    }

    private void loadUserProfile() {
        userDatabaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String nickname = snapshot.child("nickname").getValue(String.class);
                    String age = snapshot.child("age").getValue(String.class);
                    String status = snapshot.child("status").getValue(String.class);
                    String imageUriString = snapshot.child("imageUri").getValue(String.class);

                    // --- ตั้งค่าข้อมูลที่ Header ---
                    binding.tvNickname.setText(nickname != null ? nickname : "N/A");
                    binding.tvAge.setText("อายุ: " + (age != null ? age : "N/A"));

                    String majorOrOccupationText = "N/A";
                    if ("Student".equals(status)) {
                        String major = snapshot.child("major").getValue(String.class);
                        majorOrOccupationText = (major != null && !major.isEmpty()) ? "สาขา: " + major : "สถานะ: นักเรียน";
                    } else if ("General Public".equals(status)) {
                        String occupation = snapshot.child("occupation").getValue(String.class);
                        majorOrOccupationText = (occupation != null && !occupation.isEmpty()) ? "อาชีพ: " + occupation : "สถานะ: บุคคลทั่วไป";
                    }
                    binding.tvMajorOccupation.setText(majorOrOccupationText);

                    // --- ตั้งค่าข้อมูลโปรไฟล์ใน Card ที่ซ่อนไว้ (สำหรับแสดงผลทีหลัง) ---
                    binding.tvNicknameInCard.setText(nickname);
                    binding.tvAgeInCard.setText("อายุ: " + age);
                    binding.tvMajorInCard.setText(majorOrOccupationText);

                    // โหลดรูปโปรไฟล์ (ทั้ง Header และใน Card)
                    if (imageUriString != null && !imageUriString.isEmpty()) {
                        Uri imageUri = Uri.parse(imageUriString);
                        Glide.with(HomeActivity.this).load(imageUri).placeholder(R.drawable.baseline_account_circle_24).error(R.drawable.baseline_account_circle_24).into(binding.imgProfile);
                        Glide.with(HomeActivity.this).load(imageUri).placeholder(R.drawable.baseline_account_circle_24).error(R.drawable.baseline_account_circle_24).into(binding.imgProfileInCard);
                    }

                } else {
                    Toast.makeText(HomeActivity.this, "ไม่พบข้อมูลโปรไฟล์ของคุณ", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(HomeActivity.this, CreateProfileActivity.class));
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HomeActivity.this, "ไม่สามารถเชื่อมต่อฐานข้อมูลได้", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        binding.btnHome.setOnClickListener(v -> {
            binding.groupStadiumInfo.setVisibility(View.GONE);
            binding.tvWelcomeHome.setVisibility(View.VISIBLE);
        });

        binding.btnActivities.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ChooseActivity.class);
            activityResultLauncher.launch(intent);
        });

        binding.btnProfile.setOnClickListener(v -> {
            Intent editProAct = new Intent(HomeActivity.this, EditProfileActivity.class);
            startActivity(editProAct);
        });
    }

    /**
     * เมธอดสำหรับแสดงผลกิจกรรมที่ผู้ใช้เลือกในหน้า Home (ฉบับแก้ไขใหม่ทั้งหมด)
     */
    private void displaySelectedActivity(String stadiumName, String fullActivityInfo, String stadiumImageName) {
        binding.tvWelcomeHome.setVisibility(View.GONE);
        binding.groupStadiumInfo.setVisibility(View.VISIBLE);

        String activityName = "N/A";
        String date = "N/A";
        String time = "N/A";

        if (fullActivityInfo != null && fullActivityInfo.contains(" (") && fullActivityInfo.endsWith(")")) {
            activityName = fullActivityInfo.substring(0, fullActivityInfo.indexOf(" ("));
            String dateTimePart = fullActivityInfo.substring(fullActivityInfo.indexOf("(") + 1, fullActivityInfo.length() - 1);
            String[] dateTimeParts = dateTimePart.split(" ");
            if (dateTimeParts.length == 2) {
                String originalDate = dateTimeParts[0]; // "YYYY/MM/DD"
                time = dateTimeParts[1] + " น.";

                // ******** จุดที่แก้ไข: จัดเรียงวันที่ใหม่ ********
                String[] dateParts = originalDate.split("/");
                if (dateParts.length == 3) {
                    // เรียงใหม่เป็น วัน/เดือน/ปี
                    date = dateParts[2] + "/" + dateParts[1] + "/" + dateParts[0];
                } else {
                    date = originalDate; // หากรูปแบบผิดพลาด ให้แสดงแบบเดิม
                }
                // ***********************************************

            }
        } else {
            activityName = fullActivityInfo;
        }

        binding.tvSelectedStadiumName.setText(stadiumName);
        binding.tvActivityNameInCard.setText(activityName);
        binding.tvDateInCard.setText(date); // ตั้งค่าวันที่ด้วยรูปแบบใหม่
        binding.tvTimeInCard.setText(time);

        int imageResId = getResources().getIdentifier(stadiumImageName, "drawable", getPackageName());
        if (imageResId != 0) {
            Glide.with(this).load(imageResId).into(binding.imgSelectedStadium);
        } else {
            binding.imgSelectedStadium.setImageResource(R.drawable.logomain);
        }
    }

    private void goToLoginActivity() {
        Toast.makeText(this, "เซสชันหมดอายุ กรุณาเข้าสู่ระบบอีกครั้ง", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
