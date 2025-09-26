package com.example.appfiendsfind;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreateProfileActivity extends AppCompatActivity {

    EditText nicknameLabel, ageLabel, majorLabel;
    TextView createTitle, nicknameTitle, ageTitle, genderTitle, statusTitle;
    RadioGroup genderRadioGroup, statusRadioGroup;
    RadioButton maleButton, femaleButton, studentButton, generalpublicButton;
    Button createButton;
    LinearLayout majorLayout;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nicknameLabel = findViewById(R.id.nickname_label);
        ageLabel = findViewById(R.id.age_label);
        createTitle = findViewById(R.id.create_title);
        nicknameTitle = findViewById(R.id.nickname_title);
        ageTitle = findViewById(R.id.age_title);
        genderTitle = findViewById(R.id.gender_title);
        statusTitle = findViewById(R.id.status_title);
        genderRadioGroup = findViewById(R.id.gender_radio_group);
        statusRadioGroup = findViewById(R.id.status_radio_group);
        maleButton = findViewById(R.id.male_button);
        femaleButton = findViewById(R.id.female_button);
        studentButton = findViewById(R.id.student_button);
        generalpublicButton = findViewById(R.id.generalpublic_button);
        createButton = findViewById(R.id.create_button);
        majorLayout = findViewById(R.id.major_layout);
        majorLabel = findViewById(R.id.major_label);

        statusRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.student_button){
                    majorLayout.setVisibility(View.VISIBLE);
                } else {
                    majorLayout.setVisibility(View.GONE);
                }
            }
        });

        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //เปลี่ยนไปที่หน้า HomeActivity
                System.out.println("Create Profile");
                Intent createAct = new Intent(getApplicationContext(), HomeActivity.class);
                startActivity(createAct);
            }
        });

    }
}