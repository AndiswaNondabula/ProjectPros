package com.example.careerpath;



import android.app.ProgressDialog;

import android.content.Intent;

import android.content.SharedPreferences;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import android.text.TextUtils;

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

    private EditText etUsername, etPassword; // optional if in XML

    private Button btnUpdateProfile, btnDeleteProfile;

    private TextView tvUsername;



    private String currentUsername;

    private boolean isEditing = false;

    private JSONObject originalProfileData; // snapshot to restore on cancel



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeViews(view);



        currentUsername = getCurrentUsername();

        // username should not be editable

        setEditTextsEnabled(false);



        loadProfileData();

        setupButtonListeners();

        return view;

    }



    private void initializeViews(View view) {

        tvUsername   = view.findViewById(R.id.tvUsername);

        etFirstName  = view.findViewById(R.id.etFirstName);

        etLastName   = view.findViewById(R.id.etSurname);

        etEmail      = view.findViewById(R.id.etEmail);

        etPhone      = view.findViewById(R.id.etPhoneNo);

        etDob        = view.findViewById(R.id.etDOB);

        etGrade      = view.findViewById(R.id.grade);



        // optional in layout

        etUsername   = view.findViewById(R.id.etUsername);

        etPassword   = view.findViewById(R.id.etPassword);



        btnUpdateProfile = view.findViewById(R.id.updateBtn);

        btnDeleteProfile = view.findViewById(R.id.deleteBtn);

    }



    private String getCurrentUsername() {

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE);

        return prefs.getString("username", "");

    }



    private void loadProfileData() {

        ProgressDialog pd = new ProgressDialog(requireActivity());

        pd.setMessage("Loading profile...");

        pd.setCancelable(false);

        pd.show();



        if (TextUtils.isEmpty(currentUsername)) {

            pd.dismiss();

            Toast.makeText(requireActivity(), "No username in session. Please login again.", Toast.LENGTH_LONG).show();

            return;

        }



        apiHandler.getProfile(requireActivity(), currentUsername, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                pd.dismiss();

                try {

                    JSONObject root = new JSONObject(response);



                    if (root.has("status") && !"success".equalsIgnoreCase(root.optString("status"))) {

                        Toast.makeText(requireActivity(), root.optString("message","Failed to load profile"), Toast.LENGTH_LONG).show();

                        return;

                    }



                    JSONObject profile = root.has("profile") && root.optJSONObject("profile") != null

                            ? root.getJSONObject("profile")

                            : root;



                    originalProfileData = new JSONObject(profile.toString());

                    displayProfileData(profile);

                } catch (Exception e) {

                    Toast.makeText(requireActivity(), "Parse error. See logcat.", Toast.LENGTH_LONG).show();

                    e.printStackTrace();

                }

            }

            @Override public void onError(String error) {

                pd.dismiss();

                Toast.makeText(requireActivity(), "Error: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }



    private void displayProfileData(JSONObject p) throws JSONException {

        String username = p.optString("username", "");

        String first    = p.optString("firstName", p.optString("name", ""));

        String last     = p.optString("lastName",  p.optString("surname", ""));

        String email    = p.optString("email", "");

        String phone    = p.optString("phoneNo", p.optString("phone", ""));

        String dob      = p.optString("userDoB", p.optString("dob", ""));

        String gradeStr = p.has("grade") ? String.valueOf(p.optInt("grade")) : p.optString("studentGrade", "");





        if (etUsername != null) etUsername.setText(username);

        etFirstName.setText(first);

        etLastName.setText(last);

        etEmail.setText(email);

        etPhone.setText(phone);

        etDob.setText(dob);

        etGrade.setText(gradeStr);

    }



    private void setupButtonListeners() {

        btnUpdateProfile.setOnClickListener(v -> {

            if (!isEditing) {

                showConfirmDialog("Are you sure you want to make changes to your profile?", this::enableEditingMode);

            } else {

                updateProfile(); // save

            }

        });



        btnDeleteProfile.setOnClickListener(v -> {

            if (isEditing) {

                showConfirmDialog("Discard changes? None of the changes will be saved.", this::cancelEditing);

            } else {

                showDeleteConfirmation();

            }

        });

    }



    private void setEditTextsEnabled(boolean enabled) {

        // username should not be editable

        etUsername.setEnabled(enabled);



        etFirstName.setEnabled(enabled);

        etLastName.setEnabled(enabled);

        etEmail.setEnabled(enabled);

        etPhone.setEnabled(enabled);

        etDob.setEnabled(enabled);

        etGrade.setEnabled(enabled);



        if (etPassword != null) etPassword.setEnabled(false);

    }



    private void enableEditingMode() {

        isEditing = true;

        setEditTextsEnabled(true);

        btnUpdateProfile.setText("Save");

        btnDeleteProfile.setText("Cancel");

    }



    private void cancelEditing() {

        isEditing = false;

        btnUpdateProfile.setText("Update");

        btnDeleteProfile.setText("Delete");

        setEditTextsEnabled(false);



        if (originalProfileData != null) {

            try { displayProfileData(originalProfileData); } catch (JSONException ignored) {}

        }

    }



    private void showConfirmDialog(String message, Runnable onYes) {

        new AlertDialog.Builder(requireActivity())

                .setMessage(message)

                .setPositiveButton("Yes", (d, w) -> { if (onYes != null) onYes.run(); })

                .setNegativeButton("No", null)

                .show();

    }



    // ------------------------ UPDATE PROFILE ------------------------



    private void updateProfile() {

        ProgressDialog pd = new ProgressDialog(requireActivity());

        pd.setMessage("Updating profile...");

        pd.setCancelable(false);

        pd.show();



        try {

            JSONObject payload = new JSONObject();



            // Always send the current (old) username for the backend to locate the record

            payload.put("username", currentUsername);



            // --- USERNAME CHANGE SUPPORT ---

            String desiredUsername = (etUsername != null ? etUsername.getText().toString().trim() : "");

            String oldUsername     = currentUsername != null ? currentUsername.trim() : "";



            if (!TextUtils.isEmpty(desiredUsername) && !desiredUsername.equals(oldUsername)) {

                // Optional client validation; server does the real uniqueness check

                if (!desiredUsername.matches("^[A-Za-z0-9_\\-.]{4,32}$")) {

                    pd.dismiss();

                    Toast.makeText(requireActivity(),

                            "Username must be 4–32 chars (letters, numbers, _, -, .)",

                            Toast.LENGTH_LONG).show();

                    return;

                }

                payload.put("newUsername", desiredUsername);

            }



            // Send only changed & non-empty fields (same as your existing logic)

            putIfChanged(payload, "firstName", etFirstName.getText().toString());

            putIfChanged(payload, "lastName",  etLastName.getText().toString());

            putIfChanged(payload, "email",     etEmail.getText().toString());

            putIfChanged(payload, "phoneNo",   etPhone.getText().toString());

            putIfChanged(payload, "userDoB",   etDob.getText().toString());



            String gradeTxt = etGrade.getText().toString().trim();

            if (!TextUtils.isEmpty(gradeTxt)) {

                int g = Integer.parseInt(gradeTxt);

                if (originalProfileData == null || g != originalProfileData.optInt("grade", -999)) {

                    payload.put("grade", g);

                }

            }



            // Only "username" present → nothing changed

            if (payload.length() == 1) {

                pd.dismiss();

                Toast.makeText(requireActivity(), "No changes to save", Toast.LENGTH_SHORT).show();

                return;

            }



            apiHandler.updateProfile(requireActivity(), currentUsername, payload, new apiHandler.ApiCallback() {

                @Override public void onSuccess(String response) {

                    pd.dismiss();

                    try {

                        JSONObject res = new JSONObject(response);

                        if ("success".equalsIgnoreCase(res.optString("status"))) {



                            // If server confirms username changed, update app session + labels

                            String effectiveUsername = res.optString("username",

                                    !TextUtils.isEmpty(desiredUsername) ? desiredUsername : currentUsername);



                            if (!TextUtils.isEmpty(effectiveUsername) && !effectiveUsername.equals(currentUsername)) {

                                currentUsername = effectiveUsername;

                                updateSessionUsername(effectiveUsername); // <- update SharedPreferences

                                if (tvUsername != null) tvUsername.setText(effectiveUsername);

                                if (etUsername != null) etUsername.setText(effectiveUsername);

                            }



                            // Freeze UI and rebuild snapshot

                            isEditing = false;

                            btnUpdateProfile.setText("Update");

                            btnDeleteProfile.setText("Delete");

                            setEditTextsEnabled(false);



                            originalProfileData = new JSONObject();

                            originalProfileData.put("username", currentUsername);

                            originalProfileData.put("firstName", etFirstName.getText().toString());

                            originalProfileData.put("lastName",  etLastName.getText().toString());

                            originalProfileData.put("email",     etEmail.getText().toString());

                            originalProfileData.put("phoneNo",   etPhone.getText().toString());

                            originalProfileData.put("userDoB",   etDob.getText().toString());

                            if (!TextUtils.isEmpty(etGrade.getText().toString()))

                                originalProfileData.put("grade", Integer.parseInt(etGrade.getText().toString()));



                            Toast.makeText(requireActivity(), "Profile updated", Toast.LENGTH_SHORT).show();

                            // SHOW confirmation popup after successful update
                            try {
                                android.app.Dialog dialog = new android.app.Dialog(requireActivity());
                                dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
                                dialog.setContentView(R.layout.conf_profile_updated);
                                dialog.setCancelable(true);

                                if (dialog.getWindow() != null) {
                                    dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                                    dialog.getWindow().setLayout(
                                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                                    );
                                }

                                android.widget.ImageButton exitBtn = dialog.findViewById(R.id.btn_exit);
                                if (exitBtn != null) {
                                    exitBtn.setOnClickListener(v2 -> dialog.dismiss());
                                }

                                dialog.show();
                            } catch (Exception ignored) {}

                        } else {

                            Toast.makeText(requireActivity(),

                                    res.optString("message","Update failed"),

                                    Toast.LENGTH_LONG).show();

                        }

                    } catch (Exception e) {

                        Toast.makeText(requireActivity(), "Parse error", Toast.LENGTH_SHORT).show();

                    }

                }

                @Override public void onError(String error) {

                    pd.dismiss();

                    Toast.makeText(requireActivity(), "Update error: " + error, Toast.LENGTH_LONG).show();

                }

            });



        } catch (NumberFormatException nfe) {

            pd.dismiss();

            Toast.makeText(requireActivity(), "Please enter a valid grade (number)", Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {

            pd.dismiss();

            Toast.makeText(requireActivity(), "Error building request", Toast.LENGTH_SHORT).show();

        }

    }

    private void updateSessionUsername(@NonNull String newUsername) {

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE);

        prefs.edit().putString("username", newUsername).apply();

    }


    private void putIfChanged(JSONObject payload, String key, String value) throws JSONException {

        String v = value == null ? "" : value.trim();

        if (TextUtils.isEmpty(v)) return;



        if (originalProfileData == null || !v.equals(originalProfileData.optString(key, ""))) {

            payload.put(key, v);

        }

    }



    // ------------------------ DELETE PROFILE ------------------------



    private void showDeleteConfirmation() {

        android.app.Dialog dialog = new android.app.Dialog(requireActivity());
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.delete_profile_prompt);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);

        // Make the rounded background visible (no default dialog frame)
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
            );

            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        androidx.appcompat.widget.AppCompatButton btnYes   = dialog.findViewById(R.id.popup_btn_yes);
        androidx.appcompat.widget.AppCompatButton btnCancel= dialog.findViewById(R.id.popup_btn_cancel);

        if (btnYes != null) {
            btnYes.setOnClickListener(v -> {
                dialog.dismiss();
                deleteProfile(); // proceed with deletion

            });

        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss()); // cancel action
        }
        dialog.show();
    }



    private void deleteProfile() {

        ProgressDialog pd = new ProgressDialog(requireActivity());

        pd.setMessage("Deleting profile...");

        pd.setCancelable(false);

        pd.show();



        apiHandler.deleteProfile(requireActivity(), currentUsername, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                pd.dismiss();

                try {

                    JSONObject res = new JSONObject(response);

                    if ("success".equalsIgnoreCase(res.optString("status"))) {

                        clearUserSession();

                        navigateToLogin();

                    } else {

                        Toast.makeText(requireActivity(), res.optString("message","Delete failed"), Toast.LENGTH_LONG).show();

                    }

                } catch (Exception e) {

                    Toast.makeText(requireActivity(), "Parse error", Toast.LENGTH_SHORT).show();

                }

            }

            @Override public void onError(String error) {

                pd.dismiss();

                Toast.makeText(requireActivity(), "Delete error: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }



    private void clearUserSession() {

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE);

        prefs.edit().clear().apply();

    }



    private void navigateToLogin() {

        // A Fragment cannot be started as an Activity.

        // Start MainActivity; since session is cleared, it will show LoginFragment.

        Toast.makeText(requireActivity(), "Profile deleted successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireActivity(), MainActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        requireActivity().finish();

    }

}