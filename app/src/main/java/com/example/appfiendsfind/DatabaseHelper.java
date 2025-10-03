package com.example.appfiendsfind;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "Signup.db";
    // ================== จุดที่แก้ไข (สำคัญ) ==================
    // เปลี่ยนเลขเวอร์ชันจาก 1 เป็น 2
    private static final int DATABASE_VERSION = 2;
    // ========================================================

    public DatabaseHelper(@Nullable Context context) {
        // อัปเดต Constructor ให้ใช้ตัวแปรเวอร์ชันใหม่
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        // ตารางเก็บข้อมูล Login
        sqLiteDatabase.execSQL("CREATE TABLE allusers(email TEXT PRIMARY KEY, username TEXT, password TEXT)");

        // ตารางใหม่สำหรับเก็บข้อมูลโปรไฟล์
        sqLiteDatabase.execSQL("CREATE TABLE profiles(" +
                "email TEXT PRIMARY KEY, " +
                "nickname TEXT, " +
                "age TEXT, " +
                "gender TEXT, " +
                "status TEXT, " +
                "major TEXT, " +
                "occupation TEXT, " +
                "image_uri TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        // ลบตารางเก่าทิ้งเมื่อมีการอัปเดตเวอร์ชัน
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS allusers");
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS profiles");
        onCreate(sqLiteDatabase); // สร้างตารางขึ้นมาใหม่ทั้งหมด
    }

    // --- เมธอดต่างๆ ของคุณ (โค้ดส่วนนี้ถูกต้องอยู่แล้ว ไม่ต้องแก้ไข) ---

    public Boolean insertData(String email, String username, String password) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("email", email);
        contentValues.put("username", username);
        contentValues.put("password", password);
        long result = MyDB.insert("allusers", null, contentValues);
        return result != -1;
    }

    public Boolean checkEmail(String email) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM allusers WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean checkUsername(String username) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM allusers WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean checkUsernamePassword(String username, String password) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM allusers WHERE username = ? AND password = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    @SuppressLint("Range")
    public String getEmailFromUsername(String username) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT email FROM allusers WHERE username = ?", new String[]{username});
        String email = null;
        if (cursor != null && cursor.moveToFirst()) {
            email = cursor.getString(cursor.getColumnIndex("email"));
        }
        if (cursor != null) {
            cursor.close();
        }
        return email;
    }

    public Boolean checkProfileExists(String email) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM profiles WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean saveProfileData(String email, String nickname, String age, String gender, String status, String major, String occupation, String imageUri) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("email", email);
        contentValues.put("nickname", nickname);
        contentValues.put("age", age);
        contentValues.put("gender", gender);
        contentValues.put("status", status);
        contentValues.put("major", major);
        contentValues.put("occupation", occupation);
        contentValues.put("image_uri", imageUri);
        long result = MyDB.insertWithOnConflict("profiles", null, contentValues, SQLiteDatabase.CONFLICT_REPLACE);
        return result != -1;
    }

    public Cursor getProfileData(String email) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM profiles WHERE email = ?", new String[]{email});
        return cursor;
    }
}
