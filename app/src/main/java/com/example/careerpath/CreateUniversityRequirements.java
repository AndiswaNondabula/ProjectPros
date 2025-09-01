package com.example.careerpath;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateUniversityRequirements extends Fragment {

    private LinearLayout universityContainer;
    private LinearLayout requiredSubjectsContainer;
    private LinearLayout requiresMarkContainer;
    private AppCompatButton submitButton;
    private RadioGroup optionsGroup;

    private List<String> subjectList;
    private List<String> universityList;
    private int apsSubjectRowCount = 0;

    public CreateUniversityRequirements() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_create_university_requirements, container, false);

        universityContainer = view.findViewById(R.id.create_university_course_requirement_section);
        requiredSubjectsContainer = view.findViewById(R.id.required_subjects_container);
        requiresMarkContainer = view.findViewById(R.id.requires_mark_container);
        submitButton = view.findViewById(R.id.button_submit);
        optionsGroup = view.findViewById(R.id.options_group);

        subjectList = Arrays.asList(getResources().getStringArray(R.array.subject_list));
        universityList = new ArrayList<>();

        // Add first university row (non-removable)
        addUniversityRow(false);

        // Add first subject row (non-removable) - regular required subjects
        addRequiredSubjectRow(false);

        // Set up radio button listener
        optionsGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioButton_yes) {
                setApsSectionEnabled(true);

                // Add first APS subject row (non-removable) if none exists
                if (requiresMarkContainer.getChildCount() == 0) {
                    addApsSubjectRow(false);
                }
            } else {
                setApsSectionEnabled(false);
            }
        });

        // Default to "No" selected
        RadioButton radioNo = view.findViewById(R.id.radioButton_no);
        radioNo.setChecked(true);

        submitButton.setOnClickListener(v -> submitRequirements());

        return view;
    }

    // Helper method to enable/disable the APS section
    private void setApsSectionEnabled(boolean enabled) {
        float alpha = enabled ? 1.0f : 0.5f;

        // Apply to all APS subject containers
        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {
            View container = requiresMarkContainer.getChildAt(i);
            container.setAlpha(alpha);
            container.setEnabled(enabled);
            setViewAndChildrenEnabled(container, enabled);
        }
    }

    // Recursive method to enable/disable all children of a view
    private void setViewAndChildrenEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View child = viewGroup.getChildAt(i);
                setViewAndChildrenEnabled(child, enabled);
            }
        }
    }

    private void addApsSubjectRow(boolean isRemovable) {
        // Create a container for the entire APS subject section
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        containerParams.setMargins(0, 0, 0, 20);
        container.setLayoutParams(containerParams);

        // Add the APS spinner row
        View apsSubjectRow = LayoutInflater.from(requireContext()).inflate(R.layout.required_aps_subject_row, container, false);
        Spinner apsSubjectSpinner = apsSubjectRow.findViewById(R.id.spinner_required_aps_subjects);
        ImageButton addBtn = apsSubjectRow.findViewById(R.id.button_add_req_sub_aps);
        ImageButton removeBtn = apsSubjectRow.findViewById(R.id.button_remove_req_sub_aps);

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                subjectList
        );
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        apsSubjectSpinner.setAdapter(subjectAdapter);

        // Create the subject label section (INSERT THE APS SCORE FOR: [subject])
        LinearLayout subjectLabelLayout = new LinearLayout(requireContext());
        subjectLabelLayout.setOrientation(LinearLayout.HORIZONTAL);
        subjectLabelLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView labelText = new TextView(requireContext());
        labelText.setText("INSERT THE APS SCORE FOR: ");
        labelText.setTextSize(18);
        labelText.setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_green));
        try {
            labelText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins_regular));
        } catch (Exception e) {
            // Fallback if font loading fails
        }

        TextView subjectText = new TextView(requireContext());
        subjectText.setId(View.generateViewId());
        subjectText.setText("");
        subjectText.setTextSize(18);
        subjectText.setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_green));
        try {
            subjectText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins_regular));
        } catch (Exception e) {
            // Fallback if font loading fails
        }

        subjectLabelLayout.addView(labelText);
        subjectLabelLayout.addView(subjectText);

        // Create APS input field for this subject
        EditText apsInput = new EditText(requireContext());
        apsInput.setHint("Insert the required mark.");
        apsInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        apsInput.setBackgroundResource(R.drawable.rounded_transparent_grey);
        apsInput.setPadding(20, 20, 20, 20);
        apsInput.setTextSize(16);
        apsInput.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black));
        apsInput.setHeight(140);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 10, 0, 30);
        apsInput.setLayoutParams(params);

        // Update subject text and APS hint when subject selection changes
        apsSubjectSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSubject = parent.getItemAtPosition(position).toString();
                subjectText.setText(selectedSubject);
                apsInput.setHint("Insert APS for " + selectedSubject);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Set initial subject text
        if (apsSubjectSpinner.getSelectedItem() != null) {
            String selectedSubject = apsSubjectSpinner.getSelectedItem().toString();
            subjectText.setText(selectedSubject);
            apsInput.setHint("Insert APS for " + selectedSubject);
        }

        // Set button visibility based on position
        int totalRows = requiresMarkContainer.getChildCount();

        if (totalRows == 0) {
            // First row: Only add button visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.GONE);
        } else {
            // Hide add button on all existing rows
            hideAddButtonsOnAllApsRows();

            // This new row is the last row: Both buttons visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.VISIBLE);

            // For existing middle rows: Only remove button visible
            updateMiddleApsRowsButtonVisibility();
        }

        addBtn.setOnClickListener(v -> {
            // Only allow adding if APS section is enabled
            if (optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes) {
                addApsSubjectRow(true);
            }
        });

        removeBtn.setOnClickListener(v -> {
            // Only allow removal if APS section is enabled
            if (optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes) {
                requiresMarkContainer.removeView(container);
                updateApsRowsButtonVisibility();
            }
        });

        // Add all views to the container
        container.addView(apsSubjectRow);
        container.addView(subjectLabelLayout);
        container.addView(apsInput);

        // Add the container to the requiresMarkContainer
        requiresMarkContainer.addView(container);
        apsSubjectRowCount++;

        // Apply current enabled state to the new row
        boolean isApsEnabled = optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes;
        container.setAlpha(isApsEnabled ? 1.0f : 0.5f);
        container.setEnabled(isApsEnabled);
        setViewAndChildrenEnabled(container, isApsEnabled);
    }

    private void updateApsRowsButtonVisibility() {
        int totalRows = requiresMarkContainer.getChildCount();

        if (totalRows == 0) return;

        if (totalRows == 1) {
            // Only one row: Only add button visible
            View firstContainer = requiresMarkContainer.getChildAt(0);
            ImageButton addBtn = firstContainer.findViewById(R.id.button_add_req_sub_aps);
            ImageButton removeBtn = firstContainer.findViewById(R.id.button_remove_req_sub_aps);

            if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
            if (removeBtn != null) removeBtn.setVisibility(View.GONE);
        } else {
            // Multiple rows: Update all rows
            for (int i = 0; i < totalRows; i++) {
                View container = requiresMarkContainer.getChildAt(i);
                ImageButton addBtn = container.findViewById(R.id.button_add_req_sub_aps);
                ImageButton removeBtn = container.findViewById(R.id.button_remove_req_sub_aps);

                if (i == totalRows - 1) {
                    // Last row: Both buttons visible
                    if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                } else {
                    // Middle rows: Only remove button visible
                    if (addBtn != null) addBtn.setVisibility(View.GONE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void updateMiddleApsRowsButtonVisibility() {
        int totalRows = requiresMarkContainer.getChildCount();

        for (int i = 0; i < totalRows - 1; i++) { // All except last row
            View container = requiresMarkContainer.getChildAt(i);
            ImageButton addBtn = container.findViewById(R.id.button_add_req_sub_aps);
            ImageButton removeBtn = container.findViewById(R.id.button_remove_req_sub_aps);

            if (addBtn != null) addBtn.setVisibility(View.GONE);
            if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
        }
    }

    private void hideAddButtonsOnAllApsRows() {
        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {
            View container = requiresMarkContainer.getChildAt(i);
            ImageButton addBtn = container.findViewById(R.id.button_add_req_sub_aps);
            if (addBtn != null) {
                addBtn.setVisibility(View.GONE);
            }
        }
    }

    private void addUniversityRow(boolean isRemovable) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.university_offering_course_row, null);
        Spinner spinner = row.findViewById(R.id.spinner_uni);
        ImageButton addBtn = row.findViewById(R.id.button_add_uni);
        ImageButton removeBtn = row.findViewById(R.id.button_remove_uni);

        fetchUniversityList(spinner);

        // Set button visibility based on position
        int totalRows = universityContainer.getChildCount();

        if (totalRows == 0) {
            // First row: Only add button visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.GONE);
        } else {
            // Hide add button on all existing rows
            hideAddButtonsOnAllUniversityRows();

            // This new row is the last row: Both buttons visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.VISIBLE);

            // For existing middle rows: Only remove button visible
            updateMiddleUniversityRowsButtonVisibility();
        }

        addBtn.setOnClickListener(v -> {
            addUniversityRow(true);
        });

        removeBtn.setOnClickListener(v -> {
            universityContainer.removeView(row);
            updateUniversityRowsButtonVisibility();
        });

        universityContainer.addView(row);
    }

    private void updateUniversityRowsButtonVisibility() {
        int totalRows = universityContainer.getChildCount();

        if (totalRows == 0) return;

        if (totalRows == 1) {
            // Only one row: Only add button visible
            View firstRow = universityContainer.getChildAt(0);
            ImageButton addBtn = firstRow.findViewById(R.id.button_add_uni);
            ImageButton removeBtn = firstRow.findViewById(R.id.button_remove_uni);

            if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
            if (removeBtn != null) removeBtn.setVisibility(View.GONE);
        } else {
            // Multiple rows: Update all rows
            for (int i = 0; i < totalRows; i++) {
                View row = universityContainer.getChildAt(i);
                ImageButton addBtn = row.findViewById(R.id.button_add_uni);
                ImageButton removeBtn = row.findViewById(R.id.button_remove_uni);

                if (i == totalRows - 1) {
                    // Last row: Both buttons visible
                    if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                } else {
                    // Middle rows: Only remove button visible
                    if (addBtn != null) addBtn.setVisibility(View.GONE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void updateMiddleUniversityRowsButtonVisibility() {
        int totalRows = universityContainer.getChildCount();

        for (int i = 0; i < totalRows - 1; i++) { // All except last row
            View row = universityContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_uni);
            ImageButton removeBtn = row.findViewById(R.id.button_remove_uni);

            if (addBtn != null) addBtn.setVisibility(View.GONE);
            if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
        }
    }

    private void fetchUniversityList(Spinner spinner) {
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        Call<List<IdName>> call = api.listUniversities();

        call.enqueue(new Callback<List<IdName>>() {
            @Override
            public void onResponse(Call<List<IdName>> call, Response<List<IdName>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    universityList.clear();
                    for (IdName uni : response.body()) {
                        universityList.add(uni.name);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, universityList);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinner.setAdapter(adapter);
                } else {
                    Toast.makeText(requireContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();
                }  }

            @Override
            public void onFailure(Call<List<IdName>> call, Throwable t) {
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }




    private void hideAddButtonsOnAllUniversityRows() {
        for (int i = 0; i < universityContainer.getChildCount(); i++) {
            View row = universityContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_uni);
            if (addBtn != null) {
                addBtn.setVisibility(View.GONE);
            }
        }
    }

    private void addRequiredSubjectRow(boolean isRemovable) {
        View subjectRow = LayoutInflater.from(requireContext()).inflate(R.layout.required_subject_row, null);
        Spinner subjectSpinner = subjectRow.findViewById(R.id.spinner_required_subjects);
        ImageButton addBtn = subjectRow.findViewById(R.id.button_add_req_sub);
        ImageButton removeBtn = subjectRow.findViewById(R.id.button_remove_req_sub);

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                subjectList
        );
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);

        // Set button visibility based on position
        int totalRows = requiredSubjectsContainer.getChildCount();

        if (totalRows == 0) {
            // First row: Only add button visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.GONE);
        } else {
            // Hide add button on all existing rows
            hideAddButtonsOnAllSubjectRows();

            // This new row is the last row: Both buttons visible
            addBtn.setVisibility(View.VISIBLE);
            removeBtn.setVisibility(View.VISIBLE);

            // For existing middle rows: Only remove button visible
            updateMiddleSubjectRowsButtonVisibility();
        }

        addBtn.setOnClickListener(v -> {
            addRequiredSubjectRow(true);
        });

        removeBtn.setOnClickListener(v -> {
            requiredSubjectsContainer.removeView(subjectRow);
            updateSubjectRowsButtonVisibility();
        });

        requiredSubjectsContainer.addView(subjectRow);
    }

    private void updateSubjectRowsButtonVisibility() {
        int totalRows = requiredSubjectsContainer.getChildCount();

        if (totalRows == 0) return;

        if (totalRows == 1) {
            // Only one row: Only add button visible
            View firstRow = requiredSubjectsContainer.getChildAt(0);
            ImageButton addBtn = firstRow.findViewById(R.id.button_add_req_sub);
            ImageButton removeBtn = firstRow.findViewById(R.id.button_remove_req_sub);

            if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
            if (removeBtn != null) removeBtn.setVisibility(View.GONE);
        } else {
            // Multiple rows: Update all rows
            for (int i = 0; i < totalRows; i++) {
                View row = requiredSubjectsContainer.getChildAt(i);
                ImageButton addBtn = row.findViewById(R.id.button_add_req_sub);
                ImageButton removeBtn = row.findViewById(R.id.button_remove_req_sub);

                if (i == totalRows - 1) {
                    // Last row: Both buttons visible
                    if (addBtn != null) addBtn.setVisibility(View.VISIBLE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                } else {
                    // Middle rows: Only remove button visible
                    if (addBtn != null) addBtn.setVisibility(View.GONE);
                    if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void updateMiddleSubjectRowsButtonVisibility() {
        int totalRows = requiredSubjectsContainer.getChildCount();

        for (int i = 0; i < totalRows - 1; i++) { // All except last row
            View row = requiredSubjectsContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_req_sub);
            ImageButton removeBtn = row.findViewById(R.id.button_remove_req_sub);

            if (addBtn != null) addBtn.setVisibility(View.GONE);
            if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
        }
    }

    private void hideAddButtonsOnAllSubjectRows() {
        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {
            View row = requiredSubjectsContainer.getChildAt(i);
            ImageButton addBtn = row.findViewById(R.id.button_add_req_sub);
            if (addBtn != null) {
                addBtn.setVisibility(View.GONE);
            }
        }
    }



    private void submitRequirements() {
        List<String> selectedUniversities = new ArrayList<>();
        for (int i = 0; i < universityContainer.getChildCount(); i++) {
            View row = universityContainer.getChildAt(i);
            Spinner spinner = row.findViewById(R.id.spinner_uni);
            selectedUniversities.add(spinner.getSelectedItem().toString());
        }

        // Get regular required subjects
        List<String> selectedSubjects = new ArrayList<>();
        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {
            View row = requiredSubjectsContainer.getChildAt(i);
            Spinner spinner = row.findViewById(R.id.spinner_required_subjects);
            selectedSubjects.add(spinner.getSelectedItem().toString());
        }

        // Get APS subjects and their scores (only if APS requirements are enabled)
        List<String> apsSubjects = new ArrayList<>();
        List<Integer> apsScores = new ArrayList<>();

        if (optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes) {
            for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {
                View container = requiresMarkContainer.getChildAt(i);

                // Find the spinner in the container
                Spinner apsSpinner = container.findViewById(R.id.spinner_required_aps_subjects);
                if (apsSpinner != null) {
                    apsSubjects.add(apsSpinner.getSelectedItem().toString());

                    // Find the EditText in the container (should be the third child)
                    if (((LinearLayout) container).getChildCount() > 2) {
                        View editTextChild = ((LinearLayout) container).getChildAt(2);
                        if (editTextChild instanceof EditText) {
                            EditText apsInput = (EditText) editTextChild;
                            String apsText = apsInput.getText().toString();
                            apsScores.add(apsText.isEmpty() ? 0 : Integer.parseInt(apsText));
                        }
                    }
                }
            }
        }

        // TODO: send all data via Retrofit
        // selectedUniversities, selectedSubjects, apsSubjects, apsScores

        Toast.makeText(requireContext(), "Requirements submitted successfully!", Toast.LENGTH_SHORT).show();
    }
}