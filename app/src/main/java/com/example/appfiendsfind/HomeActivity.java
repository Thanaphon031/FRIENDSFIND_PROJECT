package com.example.appfiendsfind;

import android.annotation.SuppressLint;
import android.content.Context; // เพิ่ม import นี้
import android.content.Intent;  // เพิ่ม import นี้ถ้าจะใช้ Intent
import android.content.SharedPreferences; // เพิ่ม import นี้
import android.os.Bundle;
import android.view.View;      // เพิ่ม import นี้ถ้าจะใช้ setOnClickListener กับ View อื่นๆ
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
// import android.widget.Toast; // เพิ่ม import นี้ถ้าจะใช้ Toast

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView; // เพิ่ม import นี้ถ้าจะอ้างอิง CardView โดยตรง
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HomeActivity extends AppCompatActivity {

    // TextViews สำหรับชื่อต่างๆ
    TextView profileUsername, stadium1Name, stadium2Name, stadiumBlackName, stadiumSunName;

    // ImageViews
    ImageView imgProfile, headerLogo, imgStadium1, imgStadium2, imgStadiumBlack, imgStadiumSun;
    Button homeButton, profileButton;
    CardView cardStadium1, cardStadium2, cardStadiumBlack, cardStadiumSun;
    GridLayout gridStadiums;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { // R.id.main คือ ID ของ root layout ใน activity_home.xml
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        profileUsername = findViewById(R.id.profileUsername);
        stadium1Name = findViewById(R.id.nameStadium1);
        stadium2Name = findViewById(R.id.nameStadium2);
        stadiumBlackName = findViewById(R.id.nameStadiumBlack);
        stadiumSunName = findViewById(R.id.nameStadiumSun);

        homeButton = findViewById(R.id.btnHome);
        profileButton = findViewById(R.id.btnProfile);

        imgProfile = findViewById(R.id.imgProfile);
        headerLogo = findViewById(R.id.headerLogo);
        imgStadium1 = findViewById(R.id.imgStadium1);
        imgStadium2 = findViewById(R.id.imgStadium2);
        imgStadiumBlack = findViewById(R.id.imgStadiumBlack);
        imgStadiumSun = findViewById(R.id.imgStadiumSun);

        cardStadium1 = findViewById(R.id.cardStadium1);
        cardStadium2 = findViewById(R.id.cardStadium2);
        cardStadiumBlack = findViewById(R.id.cardStadiumBlack);
        cardStadiumSun = findViewById(R.id.cardStadiumSun);

        gridStadiums = findViewById(R.id.grid_stadiums);

        imgStadium1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go To Choose StadiumActivity1");
                Intent stadium1Act = new Intent(HomeActivity.this, StadiumActivity1.class);
                startActivity(stadium1Act);
            }
        });

        imgStadium2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("Go To Choose StadiumActivity2");
                Intent stadium2Act = new Intent(HomeActivity.this, StadiumActivity2.class);
                startActivity(stadium2Act);
            }
        });

        imgStadiumBlack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("Go To Choose StadiumActivityBlack");
                Intent stadiumBlackAct = new Intent(HomeActivity.this, StadiumActivityBlack.class);
                startActivity(stadiumBlackAct);
            }
        });

        imgStadiumSun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("Go To Choose StadiumActivitySun");
                Intent stadiumSunAct = new Intent(HomeActivity.this, StadiumActivitySun.class);
                startActivity(stadiumSunAct);
            }
        });
    }
}
