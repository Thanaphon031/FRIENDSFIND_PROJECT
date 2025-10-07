package com.example.appfiendsfind;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

// 1. เพิ่ม import ของ View Binding และลบ import ที่ไม่ได้ใช้ออก
import com.example.appfiendsfind.databinding.ActivityStadium1Binding;

import java.util.Calendar;
import java.util.Locale;

public class StadiumActivity1 extends AppCompatActivity {

    // 2. ประกาศตัวแปร binding แค่ตัวเดียว
    private ActivityStadium1Binding binding;

    // State สำหรับการติดตามการเลือกกิจกรรม
    private String selectedActivity = null; // เก็บชื่อกิจกรรมที่ถูกเลือก
    private int selectedActivityCardId = 0; // เก็บ ID ของ CardView ที่ถูกเลือก

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 3. ตั้งค่า View Binding
        binding = ActivityStadium1Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 4. ไม่ต้องเรียก initializeViews() อีกต่อไป

        // 5. เรียก setupListeners()
        setupListeners();
    }

    // --- เราไม่ต้องการเมธอด initializeViews() อีกแล้ว ---
    // private void initializeViews() { ... }

    private void setupListeners() {
        // 6. เปลี่ยนการเรียก View ทั้งหมดมาใช้ binding
        binding.btnBack.setOnClickListener(v -> finish());

        binding.inputDate.setOnClickListener(v -> showDatePickerDialog());
        binding.inputTime.setOnClickListener(v -> showTimePickerDialog());

        binding.cardVolleyball.setOnClickListener(this::handleActivitySelection);
        binding.cardBasketball.setOnClickListener(this::handleActivitySelection);
        binding.cardBadminton.setOnClickListener(this::handleActivitySelection);
        binding.cardRunning.setOnClickListener(this::handleActivitySelection);

        // ใช้ปุ่ม btnAction ที่มีอยู่แล้วผ่าน binding
        binding.btnAction.setOnClickListener(v -> confirmAndReturnData());
    }

    // --- ฟังก์ชันสำหรับส่งข้อมูลกลับไปที่ HomeActivity (ใช้ binding) ---
    private void confirmAndReturnData() {
        String date = binding.inputDate.getText().toString();
        String time = binding.inputTime.getText().toString();

        if (selectedActivity == null) {
            Toast.makeText(this, "กรุณาเลือกกิจกรรม", Toast.LENGTH_SHORT).show();
            return;
        }
        if (date.isEmpty()) {
            Toast.makeText(this, "กรุณาเลือกวันที่", Toast.LENGTH_SHORT).show();
            return;
        }
        if (time.isEmpty()) {
            Toast.makeText(this, "กรุณาเลือกเวลา", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent resultIntent = new Intent();
        String fullActivityName = selectedActivity + " (" + date + " " + time + ")";
        resultIntent.putExtra("SELECTED_STADIUM_NAME", "ศูนย์กีฬาในร่ม 1");
        resultIntent.putExtra("SELECTED_ACTIVITY_NAME", fullActivityName);
        resultIntent.putExtra("SELECTED_STADIUM_IMAGE_NAME", "stadium1");

        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }


    // --- Logic การจัดการการเลือกกิจกรรมและการเปลี่ยนสี (ส่วนนี้เหมือนเดิม) ---
    private void handleActivitySelection(View v) {
        CardView selectedCard = (CardView) v;

        if (selectedActivityCardId != 0 && selectedActivityCardId != selectedCard.getId()) {
            CardView prevCard = findViewById(selectedActivityCardId);
            if (prevCard != null) {
                LinearLayout prevLayout = (LinearLayout) prevCard.getChildAt(0);
                prevLayout.setBackgroundResource(R.drawable.activity_button_border);
            }
        }

        LinearLayout currentLayout = (LinearLayout) selectedCard.getChildAt(0);
        currentLayout.setBackgroundResource(R.drawable.activity_button_border_selected);

        selectedActivityCardId = selectedCard.getId();
        TextView tv = (TextView) currentLayout.getChildAt(1);
        selectedActivity = tv.getText().toString();
    }

    // --- ฟังก์ชันสำหรับ Date และ Time Picker (ใช้ binding) ---
    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(), "%d/%02d/%02d", year, monthOfYear + 1, dayOfMonth);
                    binding.inputDate.setText(date);
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        final Calendar c = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    binding.inputTime.setText(time);
                },
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE),
                true); // 24-hour format
        timePickerDialog.show();
    }
}
