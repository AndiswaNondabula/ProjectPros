package com.example.careerpath;



import android.app.DatePickerDialog;

import android.content.Context;

import android.content.Intent;

import android.content.SharedPreferences;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import android.widget.EditText;

import android.widget.TextView;

import android.widget.Toast;



import androidx.activity.EdgeToEdge;

import androidx.appcompat.app.AppCompatActivity;

import androidx.core.graphics.Insets;

import androidx.core.view.ViewCompat;

import androidx.core.view.WindowInsetsCompat;



import com.example.careerpath.network.ApiClient;

import com.example.careerpath.CareerPathApi;



import org.json.JSONException;

import org.json.JSONObject;



import java.io.IOException;

import java.util.Calendar;

import java.util.Locale;



import okhttp3.MediaType;

import okhttp3.RequestBody;

import okhttp3.ResponseBody;

import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class CreateProfile extends AppCompatActivity {



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_create_profile);



        EditText firstName = findViewById(R.id.etFirstName);

        EditText lastName = findViewById(R.id.etSurname);

        EditText userName = findViewById(R.id.etUsername);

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

                        String dobString = String.format(Locale.getDefault(),

                                "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);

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



        TextView loginRedirect = findViewById(R.id.loginRedirect);

        loginRedirect.setOnClickListener(v -> {

            startActivity(new Intent(CreateProfile.this, MainActivity.class));

        });



        androidx.appcompat.widget.AppCompatButton signUpBtn = findViewById(R.id.btnSignUp);

        signUpBtn.setOnClickListener(v -> {

            String name = firstName.getText().toString().trim();

            String surname = lastName.getText().toString().trim();

            String username = userName.getText().toString().trim();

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



            JSONObject jsonObject = new JSONObject();

            try {

                jsonObject.put("username", username);

                jsonObject.put("password", password);

                jsonObject.put("firstName", name);

                jsonObject.put("lastName", surname);

                jsonObject.put("email", email);

                jsonObject.put("phoneNo", phoneNumber);

                jsonObject.put("userDoB", doB);

                jsonObject.put("grade", grade);

            } catch (JSONException e) {

                Toast.makeText(CreateProfile.this, "Error creating request JSON", Toast.LENGTH_SHORT).show();

                return;

            }



            MediaType JSON = MediaType.parse("application/json; charset=utf-8");

            RequestBody requestBody = RequestBody.create(JSON, jsonObject.toString());



            CareerPathApi userService = ApiClient.getRetrofit().create(CareerPathApi.class);

            Call<ResponseBody> call = userService.registerUser(requestBody);



            call.enqueue(new Callback<ResponseBody>() {

                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        try {
                            String responseString = response.body().string();
                            JSONObject jsonResponse = new JSONObject(responseString);
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");
                            Toast.makeText(CreateProfile.this, message, Toast.LENGTH_LONG).show();



                            if (status.equals("success")) {

                                // ✅ Save login state and user type for MainActivity
                                SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                                prefs.edit()
                                        .putBoolean("isLoggedIn", true)
                                        .putString("username", username)
                                        .putString("userType", "student")
                                        .apply();



                                showAccountCreatedPopupThenGoHome();

                            }



                        } catch (IOException | JSONException e) {

                            Toast.makeText(CreateProfile.this, "Error parsing response", Toast.LENGTH_SHORT).show();

                        }

                    } else {

                        Toast.makeText(CreateProfile.this, "Registration failed", Toast.LENGTH_LONG).show();

                    }

                }



                @Override

                public void onFailure(Call<ResponseBody> call, Throwable t) {

                    Toast.makeText(CreateProfile.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();

                }

            });

        });

    }

    private void showAccountCreatedPopupThenGoHome() {

        if (isFinishing()) return;



        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        dialog.setContentView(R.layout.accnt_created_successfuly);

        dialog.setCancelable(true);

        dialog.setCanceledOnTouchOutside(false);



        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(

                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

            );

            dialog.getWindow().setLayout(

                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,

                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT

            );

        }



        android.widget.ImageButton exit = dialog.findViewById(R.id.btn_exit);

        if (exit != null) {

            exit.setOnClickListener(v -> {

                dialog.dismiss();

                // Navigate to MainActivity exactly as before

                Intent intent = new Intent(CreateProfile.this, MainActivity.class);

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);

            });

        }



        dialog.show();

    }

}