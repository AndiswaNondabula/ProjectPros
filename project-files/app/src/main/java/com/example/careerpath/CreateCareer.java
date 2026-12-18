package com.example.careerpath;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Response;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;

public class CreateCareer extends Fragment {

    private LinearLayout careerOptionContainer;
    private AppCompatButton submitButton;
    private List<String> careerOptionsList;

    public CreateCareer() {
        // Required empty public constructor
    }

    public static CreateCareer newInstance() {
        return new CreateCareer();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        careerOptionsList = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create_career, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find the container - use the correct ID from your fragment_create_career.xml
        careerOptionContainer = view.findViewById(R.id.create_career_option_section);
        submitButton = view.findViewById(R.id.button_submit);

        // Add first career option row (non-removable)
        addCareerOptionRow(false);

        submitButton.setOnClickListener(v -> submitCareerOptions());
    }

    private void addCareerOptionRow(boolean isRemovable) {
        View careerRow = LayoutInflater.from(requireContext()).inflate(R.layout.create_career_row, null);
        EditText careerEditText = careerRow.findViewById(R.id.et_career_option);
        ImageButton addBtn = careerRow.findViewById(R.id.button_add_career);
        ImageButton removeBtn = careerRow.findViewById(R.id.button_remove_career);

        // Set button visibility based on position
        int totalRows = careerOptionContainer.getChildCount();

        if (totalRows == 0) {
            // First row: Only add button visible, remove button hidden
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.GONE);
        } else {
            // Hide add button on all existing rows
            hideAddButtonsOnAllCareerRows();

            // This new row is the last row: Both buttons visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.VISIBLE);

            // For existing middle rows: Only remove button visible
            updateMiddleCareerRowsButtonVisibility();

            // Make sure the first row's remove button is visible if there are multiple rows
            if (totalRows >= 1) {
                View firstRow = careerOptionContainer.getChildAt(0);
                ImageButton firstRemoveBtn = firstRow.findViewById(R.id.button_remove_career);
                if (firstRemoveBtn != null) {
                    firstRemoveBtn.setVisibility(View.VISIBLE);
                }
            }
        }

        addBtn.setOnClickListener(v -> {
            addCareerOptionRow(true);
        });

        removeBtn.setOnClickListener(v -> {
            careerOptionContainer.removeView(careerRow);
            updateCareerRowsButtonVisibility();
        });

        careerOptionContainer.addView(careerRow);
    }

    private void updateCareerRowsButtonVisibility() {
        int totalRows = careerOptionContainer.getChildCount();

        if (totalRows == 0) return;

        if (totalRows == 1) {
            // Only one row: Only add button visible, remove button hidden
            View firstRow = careerOptionContainer.getChildAt(0);
            ImageButton addBtn = firstRow.findViewById(R.id.button_add_career);
            ImageButton removeBtn = firstRow.findViewById(R.id.button_remove_career);

            if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
            if (removeBtn != null) removeBtn.setVisibility(View.GONE);
        } else {
            // Multiple rows: Update all rows
            for (int i = 0; i < totalRows; i++) {
                View row = careerOptionContainer.getChildAt(i);
                ImageButton addBtn = row.findViewById(R.id.button_add_career);
                ImageButton removeBtn = row.findViewById(R.id.button_remove_career);

                if (i == totalRows - 1) {
                    // Last row: Both buttons visible
                    if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                } else {
                    // Middle rows: Only remove button visible, add button hidden
                    if (addBtn != null) addBtn.setVisibility(View.GONE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void showCareerCreatedPopup() {

        if (!isAdded()) return;



        android.app.Dialog dialog = new android.app.Dialog(requireContext());

        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        dialog.setContentView(R.layout.conf_career_opt_created);  // uses your XML

        dialog.setCancelable(true);



        // Transparent window so rounded background shows

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        ImageButton btnExit = dialog.findViewById(R.id.btn_exit);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();

    }

    private void updateMiddleCareerRowsButtonVisibility() {
        int totalRows = careerOptionContainer.getChildCount();

        if (totalRows <= 1) return; // No middle rows if only 1 or 0 rows

        for (int i = 0; i < totalRows - 1; i++) { // All except last row
            View row = careerOptionContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_career);
            ImageButton removeBtn = row.findViewById(R.id.button_remove_career);

            if (addBtn != null) addBtn.setVisibility(View.GONE);
            if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
        }
    }


    private void hideAddButtonsOnAllCareerRows() {
        for (int i = 0; i < careerOptionContainer.getChildCount(); i++) {
            View row = careerOptionContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_career);
            if (addBtn != null) {
                addBtn.setVisibility(View.GONE);
            }
        }
    }

    private void submitCareerOptions() {

        careerOptionsList.clear();



        for (int i = 0; i < careerOptionContainer.getChildCount(); i++) {

            View row = careerOptionContainer.getChildAt(i);

            EditText careerEditText = row.findViewById(R.id.et_career_option);

            EditText careerDescrEditText = row.findViewById(R.id.et_career_option_description);



            String careerTitle = careerEditText.getText().toString().trim();

            String careerDesc = careerDescrEditText.getText().toString().trim();



            if (!careerTitle.isEmpty()) {

                postCareerToBackend(careerTitle, careerDesc);

            }

        }

    }

    private void postCareerToBackend(String title, String description) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        CareerOption option = new CareerOption(title, description);



        Call<ApiResponse> call = api.addCareerOption(option);

        call.enqueue(new retrofit2.Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Toast.makeText(requireContext(), response.body().message, Toast.LENGTH_SHORT).show();
                    showCareerCreatedPopup();

                } else {

                    Toast.makeText(requireContext(), "Failed to save", Toast.LENGTH_SHORT).show();

                }

            }



            @Override

            public void onFailure(Call<ApiResponse> call, Throwable t) {

                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }
}