package com.example.careerpath;

import static com.example.careerpath.RetrofitClient.get;


import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.careerpath.apiHandler.ApiCallback;

public class CreateProfile extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.create_profile);

        EditText firstName = findViewById(R.id.etFirstName);
        EditText lastName = findViewById(R.id.etSurname);
        EditText user_name = findViewById(R.id.etUsername);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText phoneNo = findViewById(R.id.etPhoneNo);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etDateOfBirth = findViewById(R.id.etDOB);
        EditText curGrade = findViewById(R.id.grade);
        etDateOfBirth.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    CreateProfile.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Format date as dd-MM-yyyy
                        String dobString = String.format(Locale.getDefault(), "%02d-%02d-%04d",
                                selectedDay, selectedMonth + 1, selectedYear);
                        etDateOfBirth.setText(dobString);
                    },
                    year, month, day);
            datePickerDialog.show();
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //redirecting user to login page if they click "Log in here"
        TextView loginRedirect = findViewById(R.id.loginRedirect);
        loginRedirect.setOnClickListener(v -> {
            Intent intent = new Intent(CreateProfile.this, LoginFragment.class);
            startActivity(intent);
        });

        //back button (redirecting to login page)
        ImageView backBtn = findViewById(R.id.backArrow);
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CreateProfile.this, LoginFragment.class);
            startActivity(intent);
        });

        //sign up button -> redirecting user to home page
        androidx.appcompat.widget.AppCompatButton signUpBtn = findViewById(R.id.btnSignUp);
        signUpBtn.setOnClickListener(v -> {

            String name = firstName.getText().toString().trim();
            String surname = lastName.getText().toString().trim();
            String username = user_name.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phoneNumber = phoneNo.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String doB = etDateOfBirth.getText().toString().trim();
            int grade;

            try {
                grade = Integer.parseInt(curGrade.getText().toString().trim());
            } catch (NumberFormatException e) {
                Toast.makeText(CreateProfile.this, "Invalid grade", Toast.LENGTH_SHORT).show();
                return;
            }

            UserProfile user = new UserProfile(username, name, surname, email, phoneNumber, password, doB);
            CareerPathApi userService = get().create(CareerPathApi.class);
            Call<String> call = userService.registerUser(user);

            apiHandler.registerUser (this, username, password, name, surname, email, phoneNumber, doB, grade, new ApiCallback() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(CreateProfile.this, message, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CreateProfile.this, HomeActivity.class);
                    startActivity(intent);
                }
                @Override
                public void onError(String error) {
                    Toast.makeText(CreateProfile.this, "Error: " + error, Toast.LENGTH_LONG).show();
                }
            });
            call.enqueue(new Callback<String>() {

                @Override
                public void onResponse(Call<String> call, Response<String> response) {
                    //pop-up message for creation of account
                    Toast.makeText(CreateProfile.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    //redirecting to home page
                    Intent intent = new Intent(CreateProfile.this, HomeActivity.class);
                    startActivity(intent);
                }

                @Override
                public void onFailure(Call<String> call, Throwable t) {
                    Toast.makeText(CreateProfile.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }}