package com.example.appfiendsfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appfiendsfind.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseHelper = new DatabaseHelper(this);

        binding.loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // ใช้ binding เพื่ออ้างอิงถึง UI elements
                String username = binding.loginUsername.getText().toString();
                String password = binding.loginPassword.getText().toString();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
                } else {
                    // 1. ตรวจสอบ Username และ Password
                    Boolean checkCredentials = databaseHelper.checkUsernamePassword(username, password);

                    if (checkCredentials) {
                        Toast.makeText(LoginActivity.this, "เข้าสู่ระบบสำเร็จ", Toast.LENGTH_SHORT).show();

                        // 2. ดึง email ที่คู่กับ username นั้นออกมา
                        String userEmail = databaseHelper.getEmailFromUsername(username);

                        // ตรวจสอบเผื่อเกิดข้อผิดพลาด (ไม่ควรเกิดถ้าข้อมูลถูกต้อง)
                        if (userEmail == null || userEmail.isEmpty()) {
                            Toast.makeText(LoginActivity.this, "เกิดข้อผิดพลาด: ไม่พบอีเมลผู้ใช้", Toast.LENGTH_LONG).show();
                            return; // หยุดการทำงาน
                        }

                        // 3. ตรวจสอบว่ามีโปรไฟล์ของผู้ใช้นี้แล้วหรือยัง (โดยใช้ email)
                        Boolean profileExists = databaseHelper.checkProfileExists(userEmail);

                        Intent intent;
                        if (profileExists) {
                            // ถ้ามีโปรไฟล์แล้ว -> ไปหน้า Home
                            intent = new Intent(getApplicationContext(), HomeActivity.class);
                        } else {
                            // ถ้ายังไม่มีโปรไฟล์ -> ไปหน้า CreateProfile
                            intent = new Intent(getApplicationContext(), CreateProfileActivity.class);
                        }

                        // 4. แนบ email ไปกับ Intent เสมอ เพื่อให้หน้าต่อไปใช้งานได้
                        intent.putExtra("USER_EMAIL", userEmail);

                        startActivity(intent);
                        finish(); // ปิดหน้า Login เพื่อไม่ให้ย้อนกลับมาได้

                    } else {
                        Toast.makeText(LoginActivity.this, "ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        binding.signupRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gotosignAct = new Intent(getApplicationContext(), SignupActivity.class);
                startActivity(gotosignAct);
            }
        });
    }
}
