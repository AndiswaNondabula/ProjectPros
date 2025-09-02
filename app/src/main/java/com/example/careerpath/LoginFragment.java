package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginFragment extends Fragment {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private static final String TAG = "LoginTest";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.login_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etUsername = view.findViewById(R.id.etUsername);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        tvRegisterLink = view.findViewById(R.id.signUp);

        // Auto login if session exists
        if (isUserLoggedIn()) {
            navigateBasedOnRole();
            return;
        }

        btnLogin.setOnClickListener(v -> {
            if (validateInput()) {
                attemptLogin();
            }
        });

        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(requireActivity(), CreateProfile.class));
        });
    }

    private boolean validateInput() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.loginUser(requireContext(), username, password, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.optString("status").equals("success")) {
                        String userType = jsonResponse.optString("userType", "user");
                        String username = jsonResponse.optString("username", "");

                        saveUserSession(username, userType);

                        Toast.makeText(requireContext(),
                                "Welcome back, " + username + "!", Toast.LENGTH_SHORT).show();

                        navigateBasedOnRole();
                    } else {
                        String errorMsg = jsonResponse.optString("message", "Unknown error");
                        Toast.makeText(requireContext(),
                                "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                } catch(JSONException e){
                    Log.e("LoginError", "JSON parsing error: " + e.getMessage()); // Log the error message"
                    Toast.makeText(requireContext(),
                            "JSON parsing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Log.e("LoginError", "Volley error: " + error); // Log the error message")
                Toast.makeText(requireContext(),
                        "Login error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveUserSession(String username, String userType) {
        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("username", username);
        editor.putString("userType", userType);

        editor.putBoolean("isLoggedIn", true);
        editor.apply();
    }

    private boolean isUserLoggedIn() {
        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        return prefs.getBoolean("isLoggedIn", false);
    }

    /**
     * Decide where to navigate depending on role.
     */
    private void navigateBasedOnRole() {
        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String role = prefs.getString("userType", "");

        if ("admin".equalsIgnoreCase(role)) {
            Navigation.findNavController(requireView()).navigate(R.id.adminHomePage);
        } else {
            Navigation.findNavController(requireView()).navigate(R.id.homePageFragment);
        }
    }

    // Helpers
    public static String getCurrentUsername(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        return prefs.getString("username", "");
    }

    public static String getUserType(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        return prefs.getString("userType", "");
    }
}
