package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import androidx.fragment.app.Fragment;
import org.json.JSONException;
import org.json.JSONObject;

public class ProfileFragment extends Fragment {

    private EditText etFirstName, etLastName, etEmail, etPhone, etDob, etGrade;
    private Button btnUpdateProfile, btnDeleteProfile;
    private TextView tvUsername;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeViews(view);
        currentUsername = getCurrentUsername();

        loadProfileData();
        setupButtonListeners();

        return view;
    }

    private void initializeViews(View view) {
        tvUsername = view.findViewById(R.id.tvUsername);
        etFirstName = view.findViewById(R.id.etFirstName);
        etLastName = view.findViewById(R.id.etSurname);
        etEmail = view.findViewById(R.id.etEmail);
        etPhone = view.findViewById(R.id.etPhoneNo);
        etDob = view.findViewById(R.id.etDOB);
        etGrade = view.findViewById(R.id.grade);

        btnUpdateProfile = view.findViewById(R.id.updateBtn);
        btnDeleteProfile = view.findViewById(R.id.deleteBtn);
    }

    private String getCurrentUsername() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE);
        return prefs.getString("username", "");
    }

    private void loadProfileData() {
        ProgressDialog progressDialog = new ProgressDialog(requireActivity());
        progressDialog.setMessage("Loading profile...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.getProfile(requireActivity(), currentUsername, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        JSONObject profile = jsonResponse.getJSONObject("profile");
                        displayProfileData(profile);
                    } else {
                        Toast.makeText(requireActivity(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(requireActivity(), "Error parsing profile data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireActivity(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displayProfileData(JSONObject profile) throws JSONException {
        // Set username
        tvUsername.setText(profile.getString("username"));

        // Pre-fill all EditText fields with user data
        etFirstName.setText(profile.getString("firstName"));
        etLastName.setText(profile.getString("lastName"));
        etEmail.setText(profile.getString("email"));
        etPhone.setText(profile.getString("phoneNo"));
        etDob.setText(profile.getString("userDoB"));
        etGrade.setText(String.valueOf(profile.getInt("grade")));
    }

    private void setupButtonListeners() {
        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnDeleteProfile.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void updateProfile() {
        ProgressDialog progressDialog = new ProgressDialog(requireActivity());
        progressDialog.setMessage("Updating profile...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        try {
            JSONObject profileData = new JSONObject();
            profileData.put("firstName", etFirstName.getText().toString());
            profileData.put("lastName", etLastName.getText().toString());
            profileData.put("email", etEmail.getText().toString());
            profileData.put("phoneNo", etPhone.getText().toString());
            profileData.put("userDoB", etDob.getText().toString());
            profileData.put("grade", Integer.parseInt(etGrade.getText().toString()));

            apiHandler.updateProfile(requireActivity(), currentUsername, profileData, new apiHandler.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    progressDialog.dismiss();
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getString("status").equals("success")) {
                            Toast.makeText(requireActivity(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireActivity(), jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(requireActivity(), "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    progressDialog.dismiss();
                    Toast.makeText(requireActivity(), "Update error: " + error, Toast.LENGTH_LONG).show();
                }
            });

        } catch (JSONException e) {
            progressDialog.dismiss();
            Toast.makeText(requireActivity(), "Error creating update request", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            progressDialog.dismiss();
            Toast.makeText(requireActivity(), "Please enter a valid grade", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireActivity())
                .setTitle("Delete Profile")
                .setMessage("Are you sure you want to delete your profile? All data will be lost permanently. This action cannot be undone.")
                .setPositiveButton("Yes", (dialog, which) -> deleteProfile())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteProfile() {
        ProgressDialog progressDialog = new ProgressDialog(requireActivity());
        progressDialog.setMessage("Deleting profile...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.deleteProfile(requireActivity(), currentUsername, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        // Clear user session and navigate to login
                        clearUserSession();
                        navigateToLogin();
                    } else {
                        Toast.makeText(requireActivity(), jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(requireActivity(), "Error parsing response", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireActivity(), "Delete error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearUserSession() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }

    private void navigateToLogin() {
        Toast.makeText(requireActivity(), "Profile deleted successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireActivity(), LoginFragment.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}