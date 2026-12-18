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

import androidx.appcompat.widget.AppCompatButton;

import androidx.core.content.ContextCompat;

import androidx.core.content.res.ResourcesCompat;

import androidx.fragment.app.Fragment;



import com.example.careerpath.GetUniReqResponse;

import com.example.careerpath.UniRequirementItem;

import com.example.careerpath.model.UpdateReqBody;



import java.util.ArrayList;

import java.util.Arrays;

import java.util.HashMap;

import java.util.List;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class UpdateUniversityRequirementsFragment extends Fragment {



    private LinearLayout requiredSubjectsContainer;

    private LinearLayout requiresMarkContainer;

    private AppCompatButton submitButton;

    private RadioGroup optionsGroup;

    private Spinner universitySpinner;

    private Spinner courseSpinner;

    private EditText editTextAPS;



    private ArrayAdapter<IdName> uniAdapter;

    private ArrayAdapter<Course> courseAdapter;



    private final List<IdName> universities = new ArrayList<>();

    private final List<Course> courses = new ArrayList<>();

    private List<String> subjectList;

    private final List<String> selectedRequiredSubjects = new ArrayList<>();



    private int selectedUniId = 0;

    private int selectedCourseId = 0;

    public UpdateUniversityRequirementsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,

                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_update_university_requirements, container, false);

        requiredSubjectsContainer = view.findViewById(R.id.required_subjects_container);
        requiresMarkContainer     = view.findViewById(R.id.requires_mark_container);
        submitButton              = view.findViewById(R.id.button_submit);
        optionsGroup              = view.findViewById(R.id.options_group);
        universitySpinner         = view.findViewById(R.id.spinner_university_name);
        courseSpinner             = view.findViewById(R.id.spinner_university_course);
        editTextAPS               = view.findViewById(R.id.editText_APS);

        subjectList = Arrays.asList(getResources().getStringArray(R.array.subject_list));

        setupSpinners();
        wireRadioGroup();

        submitButton.setOnClickListener(v -> submitUpdate());

        addRequiredSubjectRow(false);
        addApsSubjectRow(false);
        RadioButton radioNo = view.findViewById(R.id.radioButton_no);
        radioNo.setChecked(true);
        setApsSectionEnabled(false);

        return view;

    }



    // ---------- Spinners ----------

    private void setupSpinners() {

        uniAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, universities);

        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        universitySpinner.setAdapter(uniAdapter);



        courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, courses);

        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        courseSpinner.setAdapter(courseAdapter);



        fetchUniversitiesWithRequirements();



        universitySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                IdName sel = (IdName) universitySpinner.getSelectedItem();

                selectedUniId = (sel != null) ? sel.id : 0;

                if (selectedUniId > 0) {

                    fetchCoursesWithRequirements(selectedUniId);

                } else {

                    courses.clear();

                    courses.add(new Course(0, "Select Course", "Select Course"));

                    courseAdapter.notifyDataSetChanged();

                    selectedCourseId = 0;

                    clearUIToBlank();

                }

            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}

        });



        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                Course sel = (Course) courseSpinner.getSelectedItem();

                selectedCourseId = (sel != null) ? sel.getId() : 0;

                if (selectedUniId > 0 && selectedCourseId > 0) {

                    fetchExistingRequirements(selectedCourseId, selectedUniId);

                } else {

                    clearUIToBlank();

                }

            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}

        });

    }



    private void fetchUniversitiesWithRequirements() {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listUniversitiesWithRequirements().enqueue(new Callback<List<IdName>>() {

            @Override public void onResponse(Call<List<IdName>> call, Response<List<IdName>> resp) {

                if (!isAdded()) return;

                if (resp.isSuccessful() && resp.body() != null) {

                    universities.clear();

                    universities.add(new IdName(0, "Select University"));

                    universities.addAll(resp.body());

                    uniAdapter.notifyDataSetChanged();

                } else {

                    Toast.makeText(requireContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();

                }

            }

            @Override public void onFailure(Call<List<IdName>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }



    private void fetchCoursesWithRequirements(int uniId) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listCoursesWithRequirements(uniId).enqueue(new Callback<List<Course>>() {

            @Override public void onResponse(Call<List<Course>> call, Response<List<Course>> resp) {

                if (!isAdded()) return;

                courses.clear();

                courses.add(new Course(0, "Select Course", "Select Course"));

                if (resp.isSuccessful() && resp.body() != null) {

                    courses.addAll(resp.body());

                }

                courseAdapter.notifyDataSetChanged();

                courseSpinner.setSelection(0);

                selectedCourseId = 0;

                clearUIToBlank();

            }

            @Override public void onFailure(Call<List<Course>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }



    // ---------- Fetch existing (uses top-level DTOs) ----------

    private void fetchExistingRequirements(int courseId, int uniId) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.getUniversityRequirements(courseId, uniId).enqueue(new Callback<GetUniReqResponse>() {

            @Override public void onResponse(Call<GetUniReqResponse> call, Response<GetUniReqResponse> resp) {

                if (!isAdded()) return;

                if (resp.isSuccessful() && resp.body() != null) {

                    populateFromResponse(resp.body());

                } else {

                    Toast.makeText(requireContext(), "No requirements found", Toast.LENGTH_SHORT).show();

                    clearUIToBlank();

                }

            }

            @Override public void onFailure(Call<GetUniReqResponse> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }



    private void populateFromResponse(GetUniReqResponse dto) {

        editTextAPS.setText(dto.minRequiredAps > 0 ? String.valueOf(dto.minRequiredAps) : "");



        // LEFT

        requiredSubjectsContainer.removeAllViews();

        selectedRequiredSubjects.clear();



        if (dto.Unirequirements != null && !dto.Unirequirements.isEmpty()) {

            for (int i = 0; i < dto.Unirequirements.size(); i++) {

                UniRequirementItem row = dto.Unirequirements.get(i);

                View v = addRequiredSubjectRow(i != 0);

                Spinner sp = v.findViewById(R.id.spinner_required_subjects);

                setSpinnerToValue(sp, row.subject);

            }

        } else {

            addRequiredSubjectRow(false);

        }

        updateSelectedRequiredSubjects();

        updateApsSubjectSpinners();



        // RIGHT

        requiresMarkContainer.removeAllViews();

        boolean anyMin = false;



        if (dto.Unirequirements != null) {

            for (UniRequirementItem row : dto.Unirequirements) {

                if (row.hasSubjectMin != null && row.hasSubjectMin && row.minSubjectAps != null) {

                    View c = addApsSubjectRow(true);

                    Spinner apsSp = c.findViewById(R.id.spinner_required_aps_subjects);

                    setSpinnerToValue(apsSp, row.subject);

                    EditText apsEt = extractApsEditText(c);

                    if (apsEt != null) apsEt.setText(String.valueOf(Math.max(0, Math.min(7, row.minSubjectAps))));

                    anyMin = true;

                }

            }

        }



        if (anyMin) {

            ((RadioButton) requireView().findViewById(R.id.radioButton_yes)).setChecked(true);

            setApsSectionEnabled(true);

        } else {

            requiresMarkContainer.removeAllViews();

            addApsSubjectRow(false);

            ((RadioButton) requireView().findViewById(R.id.radioButton_no)).setChecked(true);

            setApsSectionEnabled(false);

        }



        updateSubjectRowsButtonVisibility();

        updateApsRowsButtonVisibility();

    }



    private void clearUIToBlank() {

        editTextAPS.setText("");

        requiredSubjectsContainer.removeAllViews();

        selectedRequiredSubjects.clear();

        addRequiredSubjectRow(false);



        requiresMarkContainer.removeAllViews();

        addApsSubjectRow(false);



        RadioButton radioNo = requireView().findViewById(R.id.radioButton_no);

        if (radioNo != null) radioNo.setChecked(true);

        setApsSectionEnabled(false);

    }



    // ---------- Radio/APS enable ----------

    private void wireRadioGroup() {

        optionsGroup.setOnCheckedChangeListener((g, checkedId) -> {

            boolean enabled = checkedId == R.id.radioButton_yes;

            setApsSectionEnabled(enabled);

            if (enabled && requiresMarkContainer.getChildCount() == 0) addApsSubjectRow(false);

        });

    }



    private void setApsSectionEnabled(boolean enabled) {

        float alpha = enabled ? 1f : 0.5f;

        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {

            View c = requiresMarkContainer.getChildAt(i);

            c.setAlpha(alpha);

            setViewAndChildrenEnabled(c, enabled);

        }

    }



    private void setViewAndChildrenEnabled(View v, boolean enabled) {

        v.setEnabled(enabled);

        if (v instanceof ViewGroup) {

            ViewGroup vg = (ViewGroup) v;

            for (int i = 0; i < vg.getChildCount(); i++) setViewAndChildrenEnabled(vg.getChildAt(i), enabled);

        }

    }



    // ---------- LEFT rows ----------

    private View addRequiredSubjectRow(boolean removable) {

        View row = LayoutInflater.from(requireContext()).inflate(R.layout.required_subject_row, null);

        Spinner subjectSpinner = row.findViewById(R.id.spinner_required_subjects);

        ImageButton addBtn     = row.findViewById(R.id.button_add_req_sub);

        ImageButton remBtn     = row.findViewById(R.id.button_remove_req_sub);



        ArrayAdapter<String> subjAdapter = new ArrayAdapter<>(requireContext(),

                android.R.layout.simple_spinner_item, subjectList);

        subjAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        subjectSpinner.setAdapter(subjAdapter);



        subjectSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                updateSelectedRequiredSubjects();

                updateApsSubjectSpinners();

            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}

        });



        int total = requiredSubjectsContainer.getChildCount();

        if (total == 0) {

            addBtn.setVisibility(View.VISIBLE);

            remBtn.setVisibility(View.GONE);

        } else {

            hideAddButtonsOnAllSubjectRows();

            addBtn.setVisibility(View.VISIBLE);

            remBtn.setVisibility(View.VISIBLE);

            updateMiddleSubjectRowsButtonVisibility();

        }



        addBtn.setOnClickListener(v -> addRequiredSubjectRow(true));

        remBtn.setOnClickListener(v -> {

            requiredSubjectsContainer.removeView(row);
            updateSubjectRowsButtonVisibility();

            updateSelectedRequiredSubjects();

            updateApsSubjectSpinners();

        });



        requiredSubjectsContainer.addView(row);

        updateSelectedRequiredSubjects();

        return row;

    }



    private void hideAddButtonsOnAllSubjectRows() {

        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {

            View r = requiredSubjectsContainer.getChildAt(i);

            ImageButton addBtn = r.findViewById(R.id.button_add_req_sub);

            if (addBtn != null) addBtn.setVisibility(View.GONE);

        }

    }

    private void updateMiddleSubjectRowsButtonVisibility() {

        int total = requiredSubjectsContainer.getChildCount();

        for (int i = 0; i < total - 1; i++) {

            View r = requiredSubjectsContainer.getChildAt(i);

            ImageButton addBtn = r.findViewById(R.id.button_add_req_sub);

            ImageButton remBtn = r.findViewById(R.id.button_remove_req_sub);

            if (addBtn != null) addBtn.setVisibility(View.GONE);

            if (remBtn != null) remBtn.setVisibility(View.VISIBLE);

        }

    }

    private void updateSubjectRowsButtonVisibility() {

        int total = requiredSubjectsContainer.getChildCount();

        if (total == 0) return;

        for (int i = 0; i < total; i++) {

            View r = requiredSubjectsContainer.getChildAt(i);

            ImageButton addBtn = r.findViewById(R.id.button_add_req_sub);

            ImageButton remBtn = r.findViewById(R.id.button_remove_req_sub);

            if (i == total - 1) {

                if (addBtn != null) addBtn.setVisibility(View.VISIBLE);

                if (remBtn != null) remBtn.setVisibility(View.VISIBLE);

            } else {

                if (addBtn != null) addBtn.setVisibility(View.GONE);

                if (remBtn != null) remBtn.setVisibility(View.VISIBLE);

            }

        }

    }



    private void updateSelectedRequiredSubjects() {

        selectedRequiredSubjects.clear();

        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {

            View r = requiredSubjectsContainer.getChildAt(i);

            Spinner sp = r.findViewById(R.id.spinner_required_subjects);

            if (sp != null && sp.getSelectedItem() != null) {

                String s = sp.getSelectedItem().toString();

                if (!selectedRequiredSubjects.contains(s)) selectedRequiredSubjects.add(s);

            }

        }

    }



    // ---------- RIGHT rows ----------

    private View addApsSubjectRow(boolean removable) {

        LinearLayout container = new LinearLayout(requireContext());

        container.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        lp.setMargins(0,0,0,20);

        container.setLayoutParams(lp);



        View apsRow = LayoutInflater.from(requireContext()).inflate(R.layout.required_aps_subject_row, container, false);

        Spinner apsSpinner = apsRow.findViewById(R.id.spinner_required_aps_subjects);

        ImageButton addBtn = apsRow.findViewById(R.id.button_add_req_sub_aps);

        ImageButton remBtn = apsRow.findViewById(R.id.button_remove_req_sub_aps);



        ArrayAdapter<String> subjAdapter = new ArrayAdapter<>(requireContext(),

                android.R.layout.simple_spinner_item, selectedRequiredSubjects);

        subjAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        apsSpinner.setAdapter(subjAdapter);



        LinearLayout label = new LinearLayout(requireContext());

        label.setOrientation(LinearLayout.HORIZONTAL);

        TextView l = new TextView(requireContext());

        l.setText("INSERT THE APS SCORE FOR: ");

        l.setTextSize(18);

        l.setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_green));

        try { l.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins_regular)); } catch (Exception ignored) {}

        TextView subjTxt = new TextView(requireContext());

        subjTxt.setTextSize(18);

        subjTxt.setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_green));

        try { subjTxt.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins_regular)); } catch (Exception ignored) {}

        label.addView(l);

        label.addView(subjTxt);



        EditText apsEt = new EditText(requireContext());

        apsEt.setHint("Insert the required APS.");

        apsEt.setInputType(InputType.TYPE_CLASS_NUMBER);

        apsEt.setBackgroundResource(R.drawable.rounded_transparent_grey);

        apsEt.setPadding(20,20,20,20);

        apsEt.setTextSize(16);

        apsEt.setHeight(140);

        InputFilter digitFilter = (source, start, end, dest, dstart, dend) -> {

            for (int i = start; i < end; i++) {

                char c = source.charAt(i);

                if (c < '1' || c > '7') return "";

            }

            return null;

        };

        apsEt.setFilters(new InputFilter[]{digitFilter, new InputFilter.LengthFilter(1)});



        apsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String s = parent.getItemAtPosition(position) != null ? parent.getItemAtPosition(position).toString() : "";

                subjTxt.setText(s);

                apsEt.setHint("Insert APS for " + s);

            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}

        });



        int total = requiresMarkContainer.getChildCount();

        if (total == 0) {

            addBtn.setVisibility(View.VISIBLE);

            remBtn.setVisibility(View.GONE);

        } else {

            hideAddButtonsOnAllApsRows();

            addBtn.setVisibility(View.VISIBLE);

            remBtn.setVisibility(View.VISIBLE);

            updateMiddleApsRowsButtonVisibility();

        }



        addBtn.setOnClickListener(v -> {

            if (optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes) addApsSubjectRow(true);

        });

        remBtn.setOnClickListener(v -> {

            if (optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes) {

                requiresMarkContainer.removeView(container);

                if (requiresMarkContainer.getChildCount() == 0) addApsSubjectRow(false);

                updateApsRowsButtonVisibility();

            }

        });



        container.addView(apsRow);

        container.addView(label);

        container.addView(apsEt);



        requiresMarkContainer.addView(container);



        boolean enabled = optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes;

        container.setAlpha(enabled ? 1f : 0.5f);

        setViewAndChildrenEnabled(container, enabled);

        return container;

    }



    private void hideAddButtonsOnAllApsRows() {

        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {

            View c = requiresMarkContainer.getChildAt(i);

            ImageButton add = c.findViewById(R.id.button_add_req_sub_aps);

            if (add != null) add.setVisibility(View.GONE);

        }

    }

    private void updateMiddleApsRowsButtonVisibility() {

        int total = requiresMarkContainer.getChildCount();

        for (int i = 0; i < total - 1; i++) {

            View c = requiresMarkContainer.getChildAt(i);

            ImageButton add = c.findViewById(R.id.button_add_req_sub_aps);

            ImageButton rem = c.findViewById(R.id.button_remove_req_sub_aps);

            if (add != null) add.setVisibility(View.GONE);

            if (rem != null) rem.setVisibility(View.VISIBLE);

        }

    }

    private void updateApsRowsButtonVisibility() {

        int total = requiresMarkContainer.getChildCount();

        if (total == 0) return;

        for (int i = 0; i < total; i++) {

            View c = requiresMarkContainer.getChildAt(i);

            ImageButton add = c.findViewById(R.id.button_add_req_sub_aps);

            ImageButton rem = c.findViewById(R.id.button_remove_req_sub_aps);

            if (i == total - 1) {

                if (add != null) add.setVisibility(View.VISIBLE);

                if (rem != null) rem.setVisibility(View.VISIBLE);

            } else {

                if (add != null) add.setVisibility(View.GONE);

                if (rem != null) rem.setVisibility(View.VISIBLE);

            }

        }

    }



    // Safely refresh every APS spinner after selectedRequiredSubjects changed

    private void updateApsSubjectSpinners() {

        for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {

            View container = requiresMarkContainer.getChildAt(i);

            Spinner apsSpinner = container.findViewById(R.id.spinner_required_aps_subjects);

            if (apsSpinner == null) continue;



            // Keep previous selection text (not index!)

            String prevText = null;

            if (apsSpinner.getAdapter() != null && apsSpinner.getSelectedItem() != null) {

                prevText = apsSpinner.getSelectedItem().toString();

            }



            // New adapter with UPDATED subjects

            ArrayAdapter<String> adapter = new ArrayAdapter<>(

                    requireContext(),

                    android.R.layout.simple_spinner_item,

                    new ArrayList<>(selectedRequiredSubjects) // copy to avoid aliasing

            );

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            apsSpinner.setAdapter(adapter);



            int count = adapter.getCount();

            if (count == 0) {

                // Nothing to select now; avoid getSelectedItem() calls elsewhere

                // Optionally, disable this row:

                apsSpinner.setEnabled(false);

                continue;

            } else {

                apsSpinner.setEnabled(true);

            }



            // Try to restore the previously selected SUBJECT by value

            int restorePos = (prevText != null) ? adapter.getPosition(prevText) : -1;

            if (restorePos >= 0) {

                apsSpinner.setSelection(restorePos, false);

            } else {

                // Clamp current selection to valid range [0, count-1]

                int current = apsSpinner.getSelectedItemPosition();

                int clamped = Math.max(0, Math.min(current, count - 1));

                apsSpinner.setSelection(clamped, false);

            }

        }

    }



    private void setSpinnerToValue(Spinner sp, String value) {

        if (sp == null || value == null) return;

        ArrayAdapter<?> ad = (ArrayAdapter<?>) sp.getAdapter();

        if (ad == null) return;

        int idx = -1;

        for (int i = 0; i < ad.getCount(); i++) {

            Object o = ad.getItem(i);

            if (o != null && value.equals(o.toString())) { idx = i; break; }

        }

        if (idx >= 0) sp.setSelection(idx);

    }



    private EditText extractApsEditText(View container) {

        if (!(container instanceof LinearLayout)) return null;

        LinearLayout ll = (LinearLayout) container;

        if (ll.getChildCount() > 2 && ll.getChildAt(2) instanceof EditText) {

            return (EditText) ll.getChildAt(2);

        }

        return null;

    }



    // ---------- Submit ----------

    private void submitUpdate() {

        IdName uni = (IdName) universitySpinner.getSelectedItem();

        if (uni == null || uni.id == 0) {

            Toast.makeText(requireContext(), "Please select a university", Toast.LENGTH_SHORT).show();

            return;

        }

        Course crs = (Course) courseSpinner.getSelectedItem();

        if (crs == null || crs.getId() == 0) {

            Toast.makeText(requireContext(), "Please select a course", Toast.LENGTH_SHORT).show();

            return;

        }



        int overallAps = 0;

        String apsTxt = editTextAPS.getText().toString().trim();

        if (!apsTxt.isEmpty()) {

            try { overallAps = Integer.parseInt(apsTxt); if (overallAps < 0) overallAps = 0; }

            catch (Exception e) { editTextAPS.setError("Enter a valid number"); return; }

        }



        List<String> requiredSubjects = new ArrayList<>();

        for (int i = 0; i < requiredSubjectsContainer.getChildCount(); i++) {

            View r = requiredSubjectsContainer.getChildAt(i);

            Spinner sp = r.findViewById(R.id.spinner_required_subjects);

            if (sp != null && sp.getSelectedItem() != null) {

                requiredSubjects.add(sp.getSelectedItem().toString());

            }

        }

        if (requiredSubjects.isEmpty()) {

            Toast.makeText(requireContext(), "Add at least one required subject", Toast.LENGTH_SHORT).show();

            return;

        }



        boolean apsEnabled = optionsGroup.getCheckedRadioButtonId() == R.id.radioButton_yes;

        HashMap<String, Integer> subjectMins = new HashMap<>();

        if (apsEnabled) {

            for (int i = 0; i < requiresMarkContainer.getChildCount(); i++) {

                View c = requiresMarkContainer.getChildAt(i);

                Spinner sp = c.findViewById(R.id.spinner_required_aps_subjects);

                if (sp == null || sp.getSelectedItem() == null) continue;

                EditText et = extractApsEditText(c);

                int v = 0;

                if (et != null) {

                    String t = et.getText().toString().trim();

                    if (!t.isEmpty()) try { v = Integer.parseInt(t); } catch (Exception ignored) {}

                    v = Math.max(0, Math.min(7, v));

                }

                subjectMins.put(sp.getSelectedItem().toString(), v);

            }

        }



        UpdateReqBody body = new UpdateReqBody();

        body.uniId = uni.id;

        body.courseId = crs.getId();

        body.minRequiredAps = overallAps;

        body.Unirequirements = new ArrayList<>();



        for (String s : requiredSubjects) {

            UniRequirementItem item = new UniRequirementItem();

            item.subject = s;

            if (subjectMins.containsKey(s)) {

                item.hasSubjectMin = true;

                item.minSubjectAps = subjectMins.get(s);

            } else {

                item.hasSubjectMin = false;

                item.minSubjectAps = null;

            }

            body.Unirequirements.add(item);

        }



        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.updateUniversityRequirements(body).enqueue(new Callback<ApiResponse>() {

            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                if (!isAdded()) return;

                if (!resp.isSuccessful()) {

                    Toast.makeText(requireContext(), "Update failed (HTTP " + resp.code() + ")", Toast.LENGTH_LONG).show();

                    return;

                }

                ApiResponse r = resp.body();

                String msg = (r != null && r.message != null && !r.message.isEmpty()) ? r.message : "Requirements updated";

                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();

                clearUIToBlank();

                // SHOW confirmation popup after successful update
                try {

                    View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.conf_prompt_for_uni_updated, null, false);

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


                // (Optional) put cursor/focus back to the first field and scroll to top
                requiredSubjectsContainer.post(() -> {
                    // focus the first subject spinner if present
                    if (requiredSubjectsContainer.getChildCount() > 0) {
                        View firstRow = requiredSubjectsContainer.getChildAt(0);
                        Spinner firstSubject = firstRow.findViewById(R.id.spinner_required_subjects);
                        if (firstSubject != null) firstSubject.requestFocus();
                    }
                    // if inside a ScrollView, scroll to top
                    View root = requireView();
                    View parent = (View) root.getParent();
                    if (parent instanceof android.widget.ScrollView) {
                        ((android.widget.ScrollView) parent).smoothScrollTo(0, 0);
                    }
                });


                // (Optional) hide keyboard if APS field had focus
                View current = requireActivity().getCurrentFocus();

                if (current != null) {
                    android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(current.getWindowToken(), 0);
                }
            }

            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {

                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }

}