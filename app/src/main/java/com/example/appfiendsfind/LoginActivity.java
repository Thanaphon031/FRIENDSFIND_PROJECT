// File: LoginActivity.java (ฉบับใหม่: ยกเครื่องเพื่อใช้ Firebase)
package com.example.appfiendsfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appfiendsfind.databinding.ActivityLoginBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;
    // เราไม่ใช้ DatabaseHelper ที่นี่แล้ว
    // private DatabaseHelper databaseHelper;

    @Override
    public void onStart() {
        super.onStart();
        // ส่วนนี้จะทำงานตอนเปิดแอปครั้งแรก หรือตอนกลับมาที่หน้านี้
        mAuth = FirebaseAuth.getInstance(); // ต้อง khởi tạo mAuth ก่อนใช้งาน
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // ถ้ามีผู้ใช้ล็อกอินค้างอยู่ (ใน Firebase) ให้ไปตรวจสอบโปรไฟล์และไปต่อเลย
            checkProfileAndNavigate();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Khởi tạo (initialize) Firebase Auth, Database Reference และ SessionManager
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");
        sessionManager = new SessionManager(getApplicationContext());

        binding.loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // ใช้ ID เดิมจาก XML ของคุณคือ login_username
                String usernameOrEmail = binding.loginUsername.getText().toString().trim();
                String password = binding.loginPassword.getText().toString();

                if (usernameOrEmail.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
                    return;
                }

                binding.loginButton.setEnabled(false); // ปิดปุ่มกันกดซ้ำ
                Toast.makeText(LoginActivity.this, "กำลังเข้าสู่ระบบ...", Toast.LENGTH_SHORT).show();

                // ตรวจสอบว่าเป็น Email หรือ Username
                if (usernameOrEmail.contains("@") && usernameOrEmail.contains(".")) {
                    // ถ้ามี @ และ . ถือว่าเป็น Email, ล็อกอินโดยตรง
                    loginWithEmail(usernameOrEmail, password);
                } else {
                    // ถ้าไม่ใช่รูปแบบ Email, ถือว่าเป็น Username, ต้องไปค้นหา Email ก่อน
                    findEmailFromUsernameAndLogin(usernameOrEmail, password);
                }
            }
        });

        binding.signupRedirectText.setOnClickListener(v -> {
            Intent gotosignAct = new Intent(getApplicationContext(), SignupActivity.class);
            startActivity(gotosignAct);
        });
    }

    /**
     * ขั้นตอนที่ 1: ค้นหา Email จาก Username ใน Realtime Database
     */
    private void findEmailFromUsernameAndLogin(final String username, final String password) {
        // ใช้ Query เพื่อค้นหา child ที่มี "username" ตรงกับที่ระบุ
        // (ขั้นตอนนี้จะเร็วเพราะเราตั้งค่า Index ไว้ใน Rules แล้ว)
        Query query = databaseReference.orderByChild("username").equalTo(username);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // เจอ Username นี้ในฐานข้อมูล
                    String emailFromDb = "";
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        // ดึงค่า email จาก user ที่เจอ
                        emailFromDb = userSnapshot.child("email").getValue(String.class);
                        break; // เจอแล้วเอาคนแรกเลย
                    }

                    if (emailFromDb != null && !emailFromDb.isEmpty()) {
                        // เมื่อได้ Email แล้ว ก็ทำการล็อกอินตามปกติ
                        loginWithEmail(emailFromDb, password);
                    } else {
                        Toast.makeText(LoginActivity.this, "เกิดข้อผิดพลาด: ไม่พบอีเมลที่ผูกกับ Username นี้", Toast.LENGTH_SHORT).show();
                        binding.loginButton.setEnabled(true);
                    }
                } else {
                    // ไม่เจอ Username นี้ในฐานข้อมูล
                    Toast.makeText(LoginActivity.this, "ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                    binding.loginButton.setEnabled(true);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(LoginActivity.this, "เกิดข้อผิดพลาดในการเชื่อมต่อฐานข้อมูล", Toast.LENGTH_SHORT).show();
                binding.loginButton.setEnabled(true);
            }
        });
    }

    /**
     * ขั้นตอนที่ 2: ทำการล็อกอินด้วย Email และ Password (เป็นขั้นตอนสุดท้ายเสมอ)
     */
    private void loginWithEmail(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "เข้าสู่ระบบสำเร็จ", Toast.LENGTH_SHORT).show();

                            // บันทึก Session ด้วยอีเมล เพื่อให้หน้า Home รู้ว่าใครล็อกอิน
                            sessionManager.createLoginSession(email);

                            // ตรวจสอบโปรไฟล์หลังจากล็อกอินสำเร็จ
                            checkProfileAndNavigate();
                        } else {
                            // ล็อกอินล้มเหลว (Email หรือ Password ผิด)
                            Toast.makeText(LoginActivity.this, "ชื่อผู้ใช้/อีเมล หรือรหัสผ่านไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                            binding.loginButton.setEnabled(true);
                        }
                    }
                });
    }

    /**
     * ขั้นตอนที่ 3: ตรวจสอบว่าผู้ใช้สร้างโปรไฟล์แล้วหรือยัง แล้วพาไปหน้าที่ถูกต้อง
     */
    private void checkProfileAndNavigate() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            // ไม่ควรจะเกิดขึ้นได้ถ้าเรียกใช้หลังล็อกอินสำเร็จ
            binding.loginButton.setEnabled(true);
            return;
        }

        // ไปเช็คที่ Realtime Database ภายใต้ UID ของผู้ใช้ ว่ามีข้อมูลโปรไฟล์ (เช่น nickname) หรือยัง
        databaseReference.child(user.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Intent intent;
                // เราเช็คว่ามี key "nickname" อยู่ในโหนดของผู้ใช้หรือไม่
                if (snapshot.hasChild("nickname")) {
                    // ถ้ามี "nickname" แล้ว แปลว่าสร้างโปรไฟล์แล้ว -> ไปหน้า Home
                    intent = new Intent(getApplicationContext(), HomeActivity.class);
                } else {
                    // ถ้ายังไม่มี -> ไปหน้าสร้างโปรไฟล์
                    intent = new Intent(getApplicationContext(), CreateProfileActivity.class);
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish(); // ปิดหน้า Login ไปเลย
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "ไม่สามารถตรวจสอบข้อมูลโปรไฟล์ได้", Toast.LENGTH_SHORT).show();
                binding.loginButton.setEnabled(true);
            }
        });
    }
}
