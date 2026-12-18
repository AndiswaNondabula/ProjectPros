package com.example.careerpath;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.careerpath.Career;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CareerChoiceActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CareerAdapter adapter;
    private Button btnSave;
    private ProgressDialog progressDialog;
    private String currentUsername;
    private List<Career> allCareers = new ArrayList<>();
    private Set<Integer> selectedCareers = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choose_careers);

        currentUsername = LoginFragment.getCurrentUsername(this);
        recyclerView = findViewById(R.id.rvCareers);
        btnSave = findViewById(R.id.btnSaveCareerChoices);

        setupRecyclerView();
        loadCareerOptions();

        btnSave.setOnClickListener(v -> saveCareerChoices());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CareerAdapter(allCareers, new CareerAdapter.OnCareerClickListener() {
            @Override
            public void onCareerSelected(int careerID, boolean isSelected) {
                if (isSelected) {
                    selectedCareers.add(careerID);
                } else {
                    showRemoveConfirmation(careerID);
                }
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadCareerOptions() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading career options...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.getCareerOptions(this, currentUsername, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        JSONArray careersArray = jsonResponse.getJSONArray("careers");
                        allCareers.clear();
                        selectedCareers.clear();

                        for (int i = 0; i < careersArray.length(); i++) {
                            JSONObject careerJson = careersArray.getJSONObject(i);
                            Career career = new Career(
                                    careerJson.getInt("careerID"),
                                    careerJson.getString("title"),
                                    careerJson.getString("description"),
                                    careerJson.getBoolean("isSelected")
                            );
                            allCareers.add(career);

                            if (career.isSelected()) {
                                selectedCareers.add(career.getCareerID());
                            }
                        }

                        adapter.notifyDataSetChanged();
                        updateSaveButtonText();
                    }
                } catch (JSONException e) {
                    Toast.makeText(CareerChoiceActivity.this, "Error parsing careers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(CareerChoiceActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showRemoveConfirmation(int careerID) {

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.choose_career_rem_prompt);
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

        // Yes button removes career
        androidx.appcompat.widget.AppCompatButton btnYes = dialog.findViewById(R.id.popup_btn_yes);
        if (btnYes != null) {
            btnYes.setOnClickListener(v -> {
                selectedCareers.remove(careerID);
                adapter.updateCareerSelection(careerID, false);
                updateSaveButtonText();
                removeCareerFromServer(careerID);
                dialog.dismiss();
            });
        }

        // Cancel button keeps it selected
        androidx.appcompat.widget.AppCompatButton btnCancel = dialog.findViewById(R.id.popup_btn_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                selectedCareers.add(careerID);
                adapter.updateCareerSelection(careerID, true);
                dialog.dismiss();

            });

        }
        dialog.show();
    }

    private void removeCareerFromServer(int careerID) {
        apiHandler.removeCareerChoice(this, currentUsername, careerID, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // Optional: Show message or handle success
            }

            @Override
            public void onError(String error) {
                Toast.makeText(CareerChoiceActivity.this, "Remove error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveCareerChoices() {
        if (selectedCareers.isEmpty()) {
            Toast.makeText(this, "Please select at least one career", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Saving your career choices...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        JSONArray selectedArray = new JSONArray();
        for (Integer careerID : selectedCareers) {
            selectedArray.put(careerID);
        }

        apiHandler.saveCareerChoices(this, currentUsername, selectedArray, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        int savedCount = jsonResponse.getInt("savedCount");
                        Toast.makeText(CareerChoiceActivity.this,
                                savedCount + " career choices saved successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    }
                } catch (JSONException e) {
                    Toast.makeText(CareerChoiceActivity.this, "Error saving choices", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(CareerChoiceActivity.this, "Save error: " + error, Toast.LENGTH_LONG).show();
            }
        });


    }

    private void updateSaveButtonText() {
        btnSave.setText("Save");
    }
}

