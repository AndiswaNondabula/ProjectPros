package com.example.careerpath;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.fragment_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //starting 'Take Quiz' home page
        Button takeQuizButton = findViewById(R.id.button_take_quiz);
        takeQuizButton.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizStartActivity.class));
        });

        //starting 'Careers and Courses' home page
        Button careersAndCoursesBtn = findViewById(R.id.button_careers_and_courses);
        careersAndCoursesBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, CareersAndCoursesActivity.class));
        });

        //going to 'Profile Activity' if user presses profile icon
        ImageView profileIcon = findViewById(R.id.profileButton);
        profileIcon.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });


    }
}