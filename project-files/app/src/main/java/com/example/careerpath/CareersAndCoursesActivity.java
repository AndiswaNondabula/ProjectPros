package com.example.careerpath;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CareersAndCoursesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.careers_and_courses);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button chooseCareersBtn = findViewById(R.id.choose_careers_btn);
        chooseCareersBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CareersAndCoursesActivity.this, CareerChoiceStartActivity.class);
            startActivity(intent);
        });

        Button viewChosenCareersBtn = findViewById(R.id.view_chosen_careers_btn);

        viewChosenCareersBtn.setOnClickListener(v -> {

            ViewChosenCareersFragment fragment = new ViewChosenCareersFragment();



            // (Optional) pass args

            Bundle args = new Bundle();

            args.putString("username", LoginFragment.getCurrentUsername(this));

            fragment.setArguments(args);



            getSupportFragmentManager()

                    .beginTransaction()

                    .replace(R.id.main, fragment)

                    .addToBackStack(null) // so back button returns here

                    .commit();

        });

        Button viewAllCoursesBtn = findViewById(R.id.view_all_courses_btn);
        viewAllCoursesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CareersAndCoursesActivity.this, ViewAllCoursesActivity.class);
            startActivity(intent);

        });

        Button viewBookmarkedCoursesBtn = findViewById(R.id.view_bookmarked_courses_btn);
        viewBookmarkedCoursesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CareersAndCoursesActivity.this, ViewBookmarkedCourses.class);
            startActivity(intent);

        });







    }


}

