package com.example.appfiendsfind;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appfiendsfind.databinding.ActivitySignupBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignupActivity extends AppCompatActivity {

    ActivitySignupBinding binding;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        binding.signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = binding.signupEmail.getText().toString();
                String username = binding.signupUsername.getText().toString();
                String password = binding.signupPassword.getText().toString();
                String confirmPassword = binding.signupConfirmPassword.getText().toString();

                // ถ้า email ว่าง username ว่าง password ว่าง และ confirmPassword ว่าง
                if (email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show(); //แสดงข้อความแจ้งเตือน
                } else {
                    // ถ้ารหัสผ่านและยืนยันรหัสผ่านตรงกัน
                    if (password.equals(confirmPassword)) {
                        Boolean checkEmail = databaseHelper.checkEmail(email); // ตรวจสอบอีเมล
                        // ถ้าอีเมลไม่ถูกใช้งาน
                        if (checkEmail == false) {
                            Boolean insert = databaseHelper.insertData(email, username, password); // บันทึกข้อมูลลงฐานข้อมูล
                            // ถ้าบันทึกข้อมูลสำเร็จ
                            if (insert == true) {
                                Toast.makeText(SignupActivity.this, "ลงทะเบียนสำเร็จ", Toast.LENGTH_SHORT).show();
                                Intent logAct = new Intent(getApplicationContext(), LoginActivity.class);
                                startActivity(logAct);
                            } else {
                                Toast.makeText(SignupActivity.this, "ลงทะเบียนไม่สำเร็จ", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(SignupActivity.this, "มีผู้ใช้งานอยู่แล้ว", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SignupActivity.this, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        binding.loginRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //เปลี่ยนเป็นหน้า Sign Up
                System.out.println("Go To Sign Up");
                Intent gotosignAct = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(gotosignAct);
            }
        });
    }
}