package com.example.appfiendsfind; // ตรวจสอบชื่อ package ของคุณ

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.Calendar;
import java.util.Locale;

public class StadiumActivity1 extends AppCompatActivity {

    // Views ที่ต้องการใช้งาน
    private EditText inputDate;
    private EditText inputTime;
    private ImageView btnBack;
    private CardView cardVolleyball, cardBasketball, cardBadminton, cardRunning;

    // State สำหรับการติดตามการเลือกกิจกรรม
    private String selectedActivity = null; // เก็บชื่อกิจกรรมที่ถูกเลือก
    private int selectedActivityCardId = 0; // เก็บ ID ของ CardView ที่ถูกเลือก

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ตรวจสอบชื่อไฟล์ Layout ของคุณ (เช่น activity_stadium1 หรือ activity_stadium_detail)
        setContentView(R.layout.activity_stadium1);

        // 1. Initialize Views
        initializeViews();

        // 2. Set Listeners
        setupListeners();
    }

    private void initializeViews() {
        // ส่วนของ Date/Time
        inputDate = findViewById(R.id.inputDate);
        inputTime = findViewById(R.id.inputTime);

        // ส่วนของ Header
        btnBack = findViewById(R.id.btnBack);

        // ส่วนของ Activity Cards
        cardVolleyball = findViewById(R.id.cardVolleyball);
        cardBasketball = findViewById(R.id.cardBasketball);
        cardBadminton = findViewById(R.id.cardBadminton);
        cardRunning = findViewById(R.id.cardRunning);
    }

    private void setupListeners() {
        // ปุ่มย้อนกลับ
        btnBack.setOnClickListener(v -> finish());

        // Date and Time Pickers (ใช้ Method Reference เพื่อเรียก Dialog)
        inputDate.setOnClickListener(v -> showDatePickerDialog());
        inputTime.setOnClickListener(v -> showTimePickerDialog());

        // Activity Cards (ใช้ Method Reference เพื่อเรียก Logic การเลือก)
        cardVolleyball.setOnClickListener(this::handleActivitySelection);
        cardBasketball.setOnClickListener(this::handleActivitySelection);
        cardBadminton.setOnClickListener(this::handleActivitySelection);
        cardRunning.setOnClickListener(this::handleActivitySelection);

        // ปุ่มค้นหา (หากต้องการให้ทำงาน)
        // findViewById(R.id.btnAction).setOnClickListener(v -> performSearch());
    }

    // --- Logic การจัดการการเลือกกิจกรรมและการเปลี่ยนสี (Highlight) ---
    private void handleActivitySelection(View v) {
        CardView selectedCard = (CardView) v;

        // 1. Reset สีของ Card เดิม (ถ้ามี Card ถูกเลือกอยู่ก่อน)
        if (selectedActivityCardId != 0 && selectedActivityCardId != selectedCard.getId()) {
            CardView prevCard = findViewById(selectedActivityCardId);
            if (prevCard != null) {
                // CardView มี LinearLayout อยู่เป็น Child แรก (Index 0)
                LinearLayout prevLayout = (LinearLayout) prevCard.getChildAt(0);
                // เซ็ตพื้นหลังกลับไปเป็นสถานะปกติ
                prevLayout.setBackgroundResource(R.drawable.activity_button_border);
            }
        }

        // 2. Set สีของ Card ใหม่ให้ถูกไฮไลต์
        LinearLayout currentLayout = (LinearLayout) selectedCard.getChildAt(0);
        // ตั้งค่าพื้นหลังเป็นสถานะถูกเลือก (สีเขียวอ่อนจาก activity_button_border_selected.xml)
        currentLayout.setBackgroundResource(R.drawable.activity_button_border_selected);

        // 3. อัปเดตสถานะการเลือก
        selectedActivityCardId = selectedCard.getId();

        // 4. เก็บชื่อกิจกรรมที่เลือก
        // ชื่อกิจกรรมอยู่ใน TextView ซึ่งเป็น Child ที่ 2 (Index 1) ของ LinearLayout
        TextView tv = (TextView) currentLayout.getChildAt(1);
        selectedActivity = tv.getText().toString();

        Toast.makeText(this, "เลือกกิจกรรม: " + selectedActivity, Toast.LENGTH_SHORT).show();
    }

    // --- ฟังก์ชันสำหรับ Date Picker Dialog ---
    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(), "%d/%02d/%02d", year1, monthOfYear + 1, dayOfMonth);
                    inputDate.setText(date);
                },
                year, month, day);

        datePickerDialog.show();
    }

    // --- ฟังก์ชันสำหรับ Time Picker Dialog ---
    private void showTimePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minuteOfHour) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                    inputTime.setText(time);
                },
                hour, minute,
                true); // true = 24-hour format

        timePickerDialog.show();
    }

    /* private void performSearch() {
        if (selectedActivity == null) {
            Toast.makeText(this, "กรุณาเลือกกิจกรรม", Toast.LENGTH_SHORT).show();
            return;
        }
        String date = inputDate.getText().toString();
        String time = inputTime.getText().toString();

        // โค้ดการค้นหา: ส่งข้อมูลไปยัง Activity ถัดไป หรือเริ่มการค้นหา
        // Toast.makeText(this, "ค้นหา " + selectedActivity + " ในวันที่ " + date, Toast.LENGTH_LONG).show();
    }
    */
}