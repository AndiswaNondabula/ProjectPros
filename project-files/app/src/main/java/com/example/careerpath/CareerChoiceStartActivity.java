package com.example.careerpath;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class CareerChoiceStartActivity extends AppCompatActivity {
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.career_choices_hompage);

        Button startCareerChoiceBtn = findViewById(R.id.startCareerChoiceButton);
        startCareerChoiceBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CareerChoiceStartActivity.this, CareerChoiceActivity.class);
            startActivity(intent);
        });
    }



}

