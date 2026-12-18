package com.example.careerpath;

import android.os.Bundle;
import android.text.InputFilter;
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

    private LinearLayout requiredSubjectsContainer;
    private LinearLayout requiresMarkContainer;
    private AppCompatButton submitButton;
    private RadioGroup optionsGroup;
    private Spinner universitySpinner; // Added for static university spinner
    private Spinner courseSpinner;
    private List<Course> courseList;
    private EditText editTextAPS;
    private List<String> subjectList;
    private List<IdName> universityList; // Changed to store IdName objects
    private static final String SUBJECT_NONE_LABEL="-- No required subject (APS only) --";
    private int apsSubjectRowCount = 0;
    private List<String> selectedRequiredSubjects = new ArrayList<>(); // Track selected required subjects

    public CreateUniversityRequirements() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_create_university_requirements, container, false);

        // Remove universityContainer since we're using static spinner
        requiredSubjectsContainer = view.findViewById(R.id.required_subjects_container);
        requiresMarkContainer = view.findViewById(R.id.requires_mark_container);
        submitButton = view.findViewById(R.id.button_submit);
        optionsGroup = view.findViewById(R.id.options_group);

        universitySpinner = view.findViewById(R.id.spinner_university_name); // Get the static spinner
        universityList = new ArrayList<IdName>();
        // Fetch universities for the static spinner
        fetchUniversityList();

        courseSpinner = view.findViewById(R.id.spinner_university_course);
        courseList = new ArrayList<Course>();
        fetchCourseCodeList();

        subjectList = Arrays.asList(getResources().getStringArray(R.array.subject_list));

        // Add first subject row (non-removable) - regular required subjects
        addRequiredSubjectRow(false);
        addApsSubjectRow(false);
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
        setApsSectionEnabled(false);
        submitButton.setOnClickListener(v -> submitRequirements());

        editTextAPS = view.findViewById(R.id.editText_APS);

        editTextAPS.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateInput();
            }
        });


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

    private void validateInput() {
        String input = editTextAPS.getText().toString().trim();

        if (input.isEmpty()) {
            editTextAPS.setError("Please enter a number");
            return;
        }

        try {
            int value = Integer.parseInt(input);
            if (value <= 0) {
                editTextAPS.setError("Value must be greater than 0");
            } else {
                editTextAPS.setError(null);
                // Proceed with valid input
            }
        } catch (NumberFormatException e) {
            editTextAPS.setError("Please enter a valid number");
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

        // Only show subjects that were selected in the required subjects spinner
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                selectedRequiredSubjects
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
        apsInput.setHint("Insert the required APS.");
        apsInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        apsInput.setBackgroundResource(R.drawable.rounded_transparent_grey);
        apsInput.setPadding(20, 20, 20, 20);
        apsInput.setTextSize(16);
        apsInput.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black));
        apsInput.setHeight(140);

        // Add input filter to prevent values outside 0-7 range
        InputFilter digitFilter = (source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (c < '1' || c > '7') {
                    return ""; // Reject the input
                }
            }
            return null; // Accept the input
        };

        InputFilter lengthFilter = new InputFilter.LengthFilter(1);
        apsInput.setFilters(new InputFilter[]{digitFilter, lengthFilter});

        // Add input filter to prevent values outside 0-7 range
        apsInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String text = apsInput.getText().toString();
                if (!text.isEmpty()) {
                    int value = Integer.parseInt(text);
                    if (value < 0) {
                        apsInput.setText("0");
                        Toast.makeText(requireContext(), "APS score cannot be negative", Toast.LENGTH_SHORT).show();
                    } else if (value > 7) {
                        apsInput.setText("7");
                        Toast.makeText(requireContext(), "APS score cannot be greater than 7", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });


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

    private void fetchCourseCodeList(){
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        Call<List<Course>> call = api.listCourses();

        call.enqueue(new Callback<List<Course>>() {
            @Override
            public void onResponse(Call<List<Course>> call, Response<List<Course>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    courseList.clear();
                    courseList.add(new Course(0, "Select Course", "Select Course")); // Add placeholder)
                    courseList.addAll(response.body());

                    ArrayAdapter<Course> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, courseList);

                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    courseSpinner.setAdapter(adapter);
                } else {
                    Toast.makeText(requireContext(), "Failed to load courses", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Course>> call, Throwable t) {
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUniversityList() {
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        Call<List<IdName>> call = api.listUniversities();

        call.enqueue(new Callback<List<IdName>>() {
            @Override
            public void onResponse(Call<List<IdName>> call, Response<List<IdName>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    universityList.clear();
                    universityList.add(new IdName(0, "Select University")); // Add placeholder
                    universityList.addAll(response.body());

                    ArrayAdapter<IdName> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            universityList
                    );
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    universitySpinner.setAdapter(adapter);
                } else {
                    Toast.makeText(requireContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<IdName>> call, Throwable t) {
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addRequiredSubjectRow(boolean isRemovable) {
        View subjectRow = LayoutInflater.from(requireContext()).inflate(R.layout.required_subject_row, null);
        Spinner subjectSpinner = subjectRow.findViewById(R.id.spinner_required_subjects);
        ImageButton addBtn = subjectRow.findViewById(R.id.button_add_req_sub);
        ImageButton removeBtn = subjectRow.findViewById(R.id.button_remove_req_sub);

        List<String> subjectChoices = new ArrayList<>();

        subjectChoices.add(SUBJECT_NONE_LABEL);
        subjectChoices.addAll(subjectList);

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                subjectChoices
        );

        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);

        // Add listener to track selected subjects
        subjectSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateSelectedRequiredSubjects();
                updateApsSubjectSpinners();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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
            updateSelectedRequiredSubjects();
            updateApsSubjectSpinners();
        });

        requiredSubjectsContainer.addView(subjectRow);
        updateSelectedRequiredSubjects();
    }

    // Update the list of selected required subjects
    private void updateSelectedRequiredSubjects() {

        selectedRequiredSubjects.clear();



        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {

            View row = requiredSubjectsContainer.getChildAt(i);

            Spinner spinner = row.findViewById(R.id.spinner_required_subjects);

            if (spinner != null && spinner.getSelectedItem() != null) {

                String selected = spinner.getSelectedItem().toString();

                if (!SUBJECT_NONE_LABEL.equals(selected) && !selectedRequiredSubjects.contains(selected)) {

                    selectedRequiredSubjects.add(selected); // only real subjects

                }

            }

        }

        refreshApsSectionEnabled();

    }



    private void refreshApsSectionEnabled() {

        boolean anyRealSubjects = !selectedRequiredSubjects.isEmpty();

        boolean radioYes = optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes;

        setApsSectionEnabled(anyRealSubjects && radioYes);

    }

    // Update all APS subject spinners with the current selected required subjects
    private void updateApsSubjectSpinners() {
        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {
            View container = requiresMarkContainer.getChildAt(i);
            Spinner apsSpinner = container.findViewById(R.id.spinner_required_aps_subjects);

            if (apsSpinner != null) {
                String currentSelection = apsSpinner.getSelectedItem() != null ?
                        apsSpinner.getSelectedItem().toString() : "";

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        selectedRequiredSubjects
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                apsSpinner.setAdapter(adapter);

                // Try to maintain the previous selection if it still exists
                int position = selectedRequiredSubjects.indexOf(currentSelection);
                if (position >= 0) {
                    apsSpinner.setSelection(position);
                } else if (!selectedRequiredSubjects.isEmpty()) {
                    apsSpinner.setSelection(0);
                }
            }
        }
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

        // 1) Validate selections
        IdName selectedUniversity = (IdName) universitySpinner.getSelectedItem();

        if (selectedUniversity == null || selectedUniversity.id == 0) {
            Toast.makeText(requireContext(), "Please select a university", Toast.LENGTH_SHORT).show();
            return;

        }

        Course selectedCourse = (Course) courseSpinner.getSelectedItem();

        if (selectedCourse == null || selectedCourse.getId() == 0) {
            Toast.makeText(requireContext(), "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }

        // Overall min APS (for course_requirements)
        int minAPS = 0;
        String apsTxt = editTextAPS != null ? editTextAPS.getText().toString().trim() : "";

        if (!apsTxt.isEmpty()) {
            try {
                minAPS = Integer.parseInt(apsTxt);
            } catch (NumberFormatException e) {
                editTextAPS.setError("Enter a valid number");
                return;
            }
        }

        // 2) Collect required subjects (left section)
        List<String> requiredSubjects = new ArrayList<>();

        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {
            View row = requiredSubjectsContainer.getChildAt(i);
            Spinner spinner = row.findViewById(R.id.spinner_required_subjects);

            if (spinner != null && spinner.getSelectedItem() != null) {
                requiredSubjects.add(spinner.getSelectedItem().toString());
            }
        }

        // 3) Collect APS-per-subject, if enabled (right section) -> map subject -> APS
        java.util.HashMap<String, Integer> subjectApsMap = new java.util.HashMap<>();

        boolean apsEnabled = optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes;

        if (apsEnabled) {

            for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {
                View container = requiresMarkContainer.getChildAt(i);
                Spinner apsSpinner = container.findViewById(R.id.spinner_required_aps_subjects);

                if (apsSpinner == null || apsSpinner.getSelectedItem() == null) continue;

                EditText apsInput = null;

                if (container instanceof LinearLayout && ((LinearLayout) container).getChildCount() > 2) {

                    View child = ((LinearLayout) container).getChildAt(2); // your EditText position
                    if (child instanceof EditText) apsInput = (EditText) child;

                }



                int aps = 0; // 0 allowed

                if (apsInput != null) {

                    String t = apsInput.getText().toString().trim();

                    if (!t.isEmpty()) {

                        try { aps = Integer.parseInt(t); } catch (NumberFormatException ignored) {}

                    }

                    aps = Math.max(0, Math.min(7, aps)); // clamp

                }
                subjectApsMap.put(apsSpinner.getSelectedItem().toString(), aps);
            }

        }

        // ---- BUILD PAYLOAD (APS-only supported) ----
        List<UniRequirementPayload> payloadList = new ArrayList<>();

        if (requiredSubjects.isEmpty()) {

            // APS-only: create one row with null subject
            UniRequirementPayload p = new UniRequirementPayload();
            p.universityId = selectedUniversity.id;   // uniID
            p.courseId     = selectedCourse.getId();  // courseId
            p.requiredAps  = minAPS;                  // overall min APS
            p.subject      = null;                    // <-- APS-only
            p.hasSubjectMin = false;
            p.subjectMin    = null;

            payloadList.add(p);

        } else {

            // Normal: one row per subject
            for (String subj : requiredSubjects) {

                UniRequirementPayload p = new UniRequirementPayload();
                p.universityId = selectedUniversity.id;   // uniID
                p.courseId     = selectedCourse.getId();  // courseId
                p.requiredAps  = minAPS;                  // overall min APS
                p.subject      = subj;

                if (subjectApsMap.containsKey(subj)) {
                    p.hasSubjectMin = true;
                    p.subjectMin    = subjectApsMap.get(subj); // 0..7

                } else {
                    p.hasSubjectMin = false;
                    p.subjectMin    = null; // becomes NULL in DB

                }

                payloadList.add(p);

            }

        }

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.createUniversityRequirements(payloadList).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                if (!resp.isSuccessful()) {
                    String msg = "Save failed (HTTP " + resp.code() + ")";

                    try {

                        if (resp.errorBody() != null) {
                            String err = resp.errorBody().string();
                            android.util.Log.e("CreateReq", "HTTP " + resp.code() + " " + err);

                            if (!err.isEmpty()) msg = msg + ": " + err;

                        }

                    } catch (Exception ignored) {}

                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();

                    return;

                }



                ApiResponse r = resp.body();

                String okMsg = (r != null && r.message != null && !r.message.isEmpty()) ? r.message : "Requirements created";

                Toast.makeText(requireContext(), okMsg, Toast.LENGTH_SHORT).show();



                clearUI();

                // SHOW confirmation popup after successful creation
                try {

                    View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.conf_prompt_for_uni_created, null, false);

                    android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                            .setView(dialogView)
                            .setCancelable(true)
                            .create();
                    dialog.getWindow().setBackgroundDrawable( new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                    View exitBtn = dialogView.findViewById(R.id.btn_exit);

                    if (exitBtn != null) {
                        exitBtn.setOnClickListener(v2 -> dialog.dismiss());
                    }

                    dialog.show();

                } catch (Exception ignored) {}

            }



            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {

                Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }
    private void clearUI() {

        // --- Keep the same University/Course selection for faster repeated entry ---

        int uniPos   = universitySpinner.getSelectedItemPosition();

        int coursePos= courseSpinner.getSelectedItemPosition();



        // Clear overall min APS box

        if (editTextAPS != null) {

            editTextAPS.setText("");

            editTextAPS.setError(null);

        }



        // Clear left column (required subjects) and add one fresh empty row

        requiredSubjectsContainer.removeAllViews();

        selectedRequiredSubjects.clear();

        addRequiredSubjectRow(false); // first row, no remove button



        // Clear right column (per-subject APS) and default radio to "No"

        requiresMarkContainer.removeAllViews();

        RadioButton radioNo = getView().findViewById(R.id.radioButton_no);

        if (radioNo != null) radioNo.setChecked(true);

        setApsSectionEnabled(false);



        // Restore spinner selections (soft reset). Comment these two lines out if you prefer hard reset.

        if (uniPos >= 0)    universitySpinner.setSelection(uniPos);
        if (coursePos >= 0) courseSpinner.setSelection(coursePos);

         if(universitySpinner.getAdapter() != null && universitySpinner.getAdapter().getCount() > 0) {
             universitySpinner.setSelection(0);
         }

         if(courseSpinner.getAdapter() != null && courseSpinner.getAdapter().getCount() > 0) {
             courseSpinner.setSelection(0);
        }



        // Optional: move focus to first subject spinner for quick entry

        if (requiredSubjectsContainer.getChildCount() > 0) {

            View firstRow = requiredSubjectsContainer.getChildAt(0);

            Spinner firstSubject = firstRow.findViewById(R.id.spinner_required_subjects);

            if (firstSubject != null) firstSubject.requestFocus();

        }

    }
}