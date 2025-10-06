// File: SignupActivity.java (ฉบับใหม่: ยกเครื่องเพื่อใช้ Firebase)
package com.example.appfiendsfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appfiendsfind.databinding.ActivitySignupBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    // เราจะไม่ใช้ DatabaseHelper ในหน้านี้อีกต่อไป
    // private DatabaseHelper databaseHelper;

    // 1. ประกาศตัวแปรสำหรับระบบของ Firebase
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. khởi tạo (initialize) Firebase Auth และ Database Reference ไปที่โหนด "Users"
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        binding.signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // ดึงข้อมูลและตัดช่องว่างที่ไม่จำเป็นออก
                String email = binding.signupEmail.getText().toString().trim();
                String username = binding.signupUsername.getText().toString().trim();
                String password = binding.signupPassword.getText().toString();
                String confirmPassword = binding.signupConfirmPassword.getText().toString();

                // --- การตรวจสอบข้อมูลเบื้องต้น ---
                if (email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (username.contains("@") || username.contains(".")) {
                    Toast.makeText(SignupActivity.this, "Username ห้ามมีเครื่องหมาย '.' หรือ '@'", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (password.length() < 6) {
                    Toast.makeText(SignupActivity.this, "รหัสผ่านต้องมีอย่างน้อย 6 ตัวอักษร", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    Toast.makeText(SignupActivity.this, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show();
                    return;
                }

                // --- เริ่มกระบวนการสมัครสมาชิก ---
                binding.signupButton.setEnabled(false); // ปิดปุ่มกันกดซ้ำ
                Toast.makeText(SignupActivity.this, "กำลังตรวจสอบข้อมูล...", Toast.LENGTH_SHORT).show();

                // ขั้นตอนที่ 1: ตรวจสอบก่อนว่า Username นี้มีคนใช้แล้วหรือยัง
                checkUsernameAndRegister(email, username, password);
            }
        });

        binding.loginRedirectText.setOnClickListener(v -> {
            Intent gotologinAct = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(gotologinAct);
        });
    }

    /**
     * ขั้นตอนที่ 1: ตรวจสอบ Username ซ้ำใน Realtime Database ก่อน
     */
    private void checkUsernameAndRegister(final String email, final String username, final String password) {
        Query usernameQuery = databaseReference.orderByChild("username").equalTo(username);

        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // ถ้า dataSnapshot.exists() เป็น true แปลว่ามี Username นี้ในระบบแล้ว
                    Toast.makeText(SignupActivity.this, "มีผู้ใช้ชื่อนี้ในระบบแล้ว", Toast.LENGTH_SHORT).show();
                    binding.signupButton.setEnabled(true); // เปิดให้ปุ่มกดได้อีกครั้ง
                } else {
                    // ถ้าไม่ซ้ำ ให้ไปขั้นตอนต่อไป คือการสร้างบัญชีด้วย Email
                    registerUserWithEmail(email, username, password);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // กรณีเชื่อมต่อฐานข้อมูลล้มเหลว
                Toast.makeText(SignupActivity.this, "เกิดข้อผิดพลาด: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                binding.signupButton.setEnabled(true); // เปิดให้ปุ่มกดได้อีกครั้ง
            }
        });
    }

    /**
     * ขั้นตอนที่ 2: สร้างบัญชีใน Firebase Authentication ด้วย Email
     */
    private void registerUserWithEmail(final String email, final String username, final String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // สร้างบัญชีสำเร็จ ไปขั้นตอนสุดท้าย
                            Toast.makeText(SignupActivity.this, "สร้างบัญชีสำเร็จ! กำลังบันทึกข้อมูล...", Toast.LENGTH_SHORT).show();
                            saveInitialUserData(email, username);
                        } else {
                            // สร้างบัญชีล้มเหลว (ส่วนใหญ่เกิดจาก Email ซ้ำ หรือรูปแบบผิด)
                            Toast.makeText(SignupActivity.this, "ลงทะเบียนไม่สำเร็จ: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            binding.signupButton.setEnabled(true); // เปิดให้ปุ่มกดได้อีกครั้ง
                        }
                    }
                });
    }

    /**
     * ขั้นตอนที่ 3: บันทึกข้อมูลเริ่มต้น (Email, Username) ลงใน Realtime Database
     */
    private void saveInitialUserData(String email, String username) {
        String userId = mAuth.getCurrentUser().getUid(); // ดึง ID เฉพาะตัวของผู้ใช้ที่เพิ่งสร้าง

        // สร้าง Object เพื่อเก็บข้อมูล (วิธีนี้จัดการข้อมูลได้ง่าย)
        HashMap<String, Object> initialData = new HashMap<>();
        initialData.put("email", email);
        initialData.put("username", username);

        // บันทึก Object ลงใน Realtime Database ภายใต้ ID ของผู้ใช้คนนั้น
        databaseReference.child(userId).setValue(initialData)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // ทุกอย่างสำเร็จ!
                            Toast.makeText(SignupActivity.this, "ลงทะเบียนสำเร็จทั้งหมด!", Toast.LENGTH_SHORT).show();
                            Intent logAct = new Intent(getApplicationContext(), LoginActivity.class);
                            startActivity(logAct);
                            finish(); // ปิดหน้านี้ไปเลย ไม่ให้ย้อนกลับมาได้
                        } else {
                            // กรณีนี้เกิดยาก แต่ถ้าเกิดคือ บัญชีถูกสร้างแล้ว แต่เก็บ username ไม่สำเร็จ
                            Toast.makeText(SignupActivity.this, "เกิดข้อผิดพลาดในการบันทึกข้อมูลโปรไฟล์", Toast.LENGTH_SHORT).show();
                            binding.signupButton.setEnabled(true); // เปิดให้ปุ่มกดได้อีกครั้ง
                        }
                    }
                });
    }
}
