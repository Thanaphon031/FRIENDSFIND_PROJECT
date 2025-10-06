// File: SessionManager.java
package com.example.appfiendsfind;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "AppFiendsFindSession";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context _context;

    // Constructor
    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // บันทึกสถานะเมื่อล็อกอินสำเร็จ
    public void createLoginSession(String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, email);
        editor.commit(); // บันทึกข้อมูล
    }

    // ดึงข้อมูลอีเมลผู้ใช้ที่ล็อกอินอยู่
    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, null);
    }

    // ตรวจสอบว่ามีใครล็อกอินอยู่หรือไม่
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // สั่ง Logout
    public void logoutUser() {
        editor.clear(); // ล้างข้อมูลทั้งหมดใน session
        editor.commit();

        // อาจจะเพิ่มการ redirect ไปหน้า Login ที่นี่
    }
}
