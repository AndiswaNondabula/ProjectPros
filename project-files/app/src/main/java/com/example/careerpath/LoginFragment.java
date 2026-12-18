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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginFragment extends Fragment {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private static final String TAG = "LoginTest";
    private TextView tvForgotPassword;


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

        tvForgotPassword = view.findViewById(R.id.tvForgotPassword);
        tvForgotPassword.setOnClickListener(v -> showForgotRequestDialog());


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

        tvRegisterLink.setOnClickListener(v->{
            Intent intent = new Intent(requireContext(), CreateProfile.class);
            startActivity(intent);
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

        String role = requireContext()

                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

                .getString("userType", "");



        // Try #1: use the fragment-aware helper (works when hosted by a NavHostFragment)

        try {

            NavController nav = NavHostFragment.findNavController(this);

            if ("admin".equalsIgnoreCase(role)) {

                nav.navigate(R.id.adminHomePage);

            } else {

                nav.navigate(R.id.homePageFragment);

            }

            return;

        } catch (IllegalStateException ignored) {

            // fall through and try #2

        }



        // Try #2: find the NavController by the host container ID (activity view)

        try {

            NavController nav = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);

            if ("admin".equalsIgnoreCase(role)) {

                nav.navigate(R.id.adminHomePage);

            } else {

                nav.navigate(R.id.homePageFragment);

            }

            return;

        } catch (Exception ignored) {

            // fall through and try #3

        }



        // Try #3: FINAL fallback — do a plain fragment transaction (no NavComponent).

        // Make sure this container ID matches the one you actually use to swap fragments.

        int containerId = R.id.nav_host_fragment; // <- change if your container has a different ID

        Fragment target = "admin".equalsIgnoreCase(role) ? new AdminHomePage() : new HomePageFragment();

        requireActivity()

                .getSupportFragmentManager()

                .beginTransaction()

                .replace(containerId, target)

                .addToBackStack(null)

                .commit();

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

    private void showForgotRequestDialog() {

        View dialog = LayoutInflater.from(requireContext())

                .inflate(R.layout.dialog_forgot_password_request, null, false);

        EditText etUser = dialog.findViewById(R.id.etForgotUser);



        new AlertDialog.Builder(requireContext())

                .setTitle("Reset password")

                .setView(dialog)

                .setPositiveButton("Send code", (d, w) -> {

                    String u = etUser.getText().toString().trim();

                    if (u.isEmpty()) {

                        Toast.makeText(requireContext(),"Please enter your username", Toast.LENGTH_SHORT).show();

                        return;

                    }

                    requestResetCode(u);

                })

                .setNegativeButton("Cancel", null)

                .show();

    }



    private void requestResetCode(String usernameOrEmail) {

        ProgressDialog pd = new ProgressDialog(requireContext());

        pd.setMessage("Requesting reset code...");

        pd.setCancelable(false);

        pd.show();



        apiHandler.requestPasswordReset(requireContext(), usernameOrEmail, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                pd.dismiss();

                Toast.makeText(requireContext(), "Reset code sent. Check your email/SMS.", Toast.LENGTH_LONG).show();

                // Optionally show confirm dialog now

                showForgotConfirmDialog(usernameOrEmail);

            }



            @Override public void onError(String error) {

                pd.dismiss();

                Toast.makeText(requireContext(), "Reset request failed: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }



    private void showForgotConfirmDialog(String username) {

        View dialog = LayoutInflater.from(requireContext())

                .inflate(R.layout.dialog_forgot_password_confirm, null, false);

        EditText etCode = dialog.findViewById(R.id.etResetCode);

        EditText etNew = dialog.findViewById(R.id.etNewPassword);

        EditText etConfirm = dialog.findViewById(R.id.etConfirmNewPassword);



        new AlertDialog.Builder(requireContext())

                .setTitle("Enter code & new password")

                .setView(dialog)

                .setPositiveButton("Reset", (d, w) -> {

                    String code = etCode.getText().toString().trim();

                    String np   = etNew.getText().toString().trim();

                    String cp   = etConfirm.getText().toString().trim();



                    if (code.isEmpty() || np.isEmpty() || cp.isEmpty()) {

                        Toast.makeText(requireContext(), "All fields required", Toast.LENGTH_SHORT).show();

                        return;

                    }

                    if (np.length() < 6) {

                        Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();

                        return;

                    }

                    if (!np.equals(cp)) {

                        Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();

                        return;

                    }

                    confirmReset(username, code, np);

                })

                .setNegativeButton("Cancel", null)

                .show();

    }



    private void confirmReset(String username, String code, String newPassword) {

        ProgressDialog pd = new ProgressDialog(requireContext());

        pd.setMessage("Resetting password...");

        pd.setCancelable(false);

        pd.show();



        apiHandler.confirmPasswordReset(requireContext(), username, code, newPassword, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                pd.dismiss();

                Toast.makeText(requireContext(), "Password updated. Please log in.", Toast.LENGTH_LONG).show();

            }



            @Override public void onError(String error) {

                pd.dismiss();

                Toast.makeText(requireContext(), "Reset failed: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }
}