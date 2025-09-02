package com.example.careerpath;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CareerChoiceFragment extends Fragment {
    private RecyclerView recyclerView;
    private CareerAdapter adapter;
    private Button btnSave;
    private ProgressDialog progressDialog;
    private String currentUsername;
    private List<Career> allCareers = new ArrayList<>();
    private Set<Integer> selectedCareers = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.choose_careers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUsername = LoginFragment.getCurrentUsername(requireContext());
        recyclerView = view.findViewById(R.id.rvCareers);
        btnSave = view.findViewById(R.id.btnSaveCareerChoices);

        setupRecyclerView();
        loadCareerOptions();

        btnSave.setOnClickListener(v -> saveCareerChoices());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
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
        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Loading career options...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.getCareerOptions(requireContext(), currentUsername, new apiHandler.ApiCallback() {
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
                                    careerJson.getInt("requiredAPS"),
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
                    Toast.makeText(requireContext(), "Error parsing careers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showRemoveConfirmation(int careerID) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Remove Career")
                .setMessage("Are you sure you want to remove this career from your choices?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    selectedCareers.remove(careerID);
                    adapter.updateCareerSelection(careerID, false);
                    updateSaveButtonText();

                    // Optional: Remove from server immediately
                    removeCareerFromServer(careerID);
                })
                .setNegativeButton("No", (dialog, which) -> {
                    // Keep it selected
                    selectedCareers.add(careerID);
                    adapter.updateCareerSelection(careerID, true);
                })
                .show();
    }

    private void removeCareerFromServer(int careerID) {
        apiHandler.removeCareerChoice(requireContext(), currentUsername, careerID, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // Optional: Show message or handle success
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), "Remove error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveCareerChoices() {
        if (selectedCareers.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one career", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Saving your career choices...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        JSONArray selectedArray = new JSONArray();
        for (Integer careerID : selectedCareers) {
            selectedArray.put(careerID);
        }

        apiHandler.saveCareerChoices(requireContext(), currentUsername, selectedArray, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        int savedCount = jsonResponse.getInt("savedCount");
                        Toast.makeText(requireContext(),
                                savedCount + " career choices saved successfully!", Toast.LENGTH_LONG).show();

                        // Navigate back instead of finishing activity
                        if (getActivity() != null) {
                            getActivity().onBackPressed();
                        }
                    }
                } catch (JSONException e) {
                    Toast.makeText(requireContext(), "Error saving choices", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Save error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateSaveButtonText() {
        btnSave.setText("Save (" + selectedCareers.size() + " selected)");
    }
}