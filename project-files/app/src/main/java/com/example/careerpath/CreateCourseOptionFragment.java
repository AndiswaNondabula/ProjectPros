package com.example.careerpath;



import android.os.Bundle;

import android.text.TextUtils;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.EditText;

import android.widget.ImageButton;

import android.widget.LinearLayout;

import android.widget.Spinner;

import android.widget.ArrayAdapter;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;

import androidx.appcompat.widget.AppCompatButton;



import java.io.IOException;

import java.util.ArrayList;

import java.util.LinkedHashSet;

import java.util.List;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class CreateCourseOptionFragment extends Fragment {



    // Containers

    private LinearLayout uniContainer;      // existing

    private LinearLayout bursaryContainer;  // existing



    // NEW: careers dynamic container

    private LinearLayout careerContainer;



    // Course fields

    private EditText etCourseCode, etDegreeType, etCourseName;

    private AppCompatButton btnSaveCourse;



    // Data: universities (existing)

    private final List<IdName> universities = new ArrayList<>();

    private ArrayAdapter<IdName> uniAdapter;



    // Data: careers (NEW)

    private final List<IdName> careers = new ArrayList<>();

    private ArrayAdapter<IdName> careerAdapter;



    private LayoutInflater inflater;



    public CreateCourseOptionFragment() {}



    public static CreateCourseOptionFragment newInstance() {

        return new CreateCourseOptionFragment();

    }



    @Override

    public View onCreateView(@NonNull LayoutInflater inf, ViewGroup container, Bundle savedInstanceState) {

        inflater = inf;

        return inf.inflate(R.layout.fragment_create_course_option, container, false);

    }



    @Override

    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(root, savedInstanceState);



        // Containers

        uniContainer     = root.findViewById(R.id.university_offering_course_row);

        bursaryContainer = root.findViewById(R.id.bursary_links_container);

        careerContainer  = root.findViewById(R.id.career_select_container); // NEW



        // Course fields

        etCourseCode  = root.findViewById(R.id.et_course_code);

        etDegreeType  = root.findViewById(R.id.et_degree_type);

        etCourseName  = root.findViewById(R.id.et_course_name);

        btnSaveCourse = root.findViewById(R.id.btn_save_course);



        // Initial rows

        addUniversityRow(null);

        addBursaryRow(null);

        addCareerRow(null); // NEW: start with one career row



        updateUniRowButtons();

        updateBursaryRowButtons();

        updateCareerRowButtons(); // NEW



        // Adapters

        uniAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, universities);

        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);



        careerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, careers);

        careerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);



        // Fetch data

        fetchCareers();           // fills careerAdapter

        fetchUniversitiesAndAttach(); // fills uniAdapter + attaches to existing uni rows



        // Save

        btnSaveCourse.setOnClickListener(v -> onSaveCourse());

    }



    // ---------- Careers: dynamic rows (NEW) ----------



    private void addCareerRow(@Nullable View previousRow) {

        final View row = inflater.inflate(R.layout.career_select_row, careerContainer, false);



        final ImageButton addBtn = row.findViewById(R.id.button_add_career);

        final ImageButton rmBtn  = row.findViewById(R.id.button_remove_career);

        final Spinner spinner    = row.findViewById(R.id.spinner_career);



        if (careerAdapter != null) spinner.setAdapter(careerAdapter);



        addBtn.setOnClickListener(v -> {

            addBtn.setVisibility(View.GONE);   // previous row loses '+'

            addCareerRow(row);                 // add new row

            updateCareerRowButtons();

        });



        rmBtn.setOnClickListener(v -> {

            careerContainer.removeView(row);

            updateCareerRowButtons();

        });



        // Hide remove on first lone row

        if (previousRow == null && careerContainer.getChildCount() == 0) {

            rmBtn.setVisibility(View.GONE);

        }



        careerContainer.addView(row);

        updateCareerRowButtons();

    }



    private void updateCareerRowButtons() {

        int count = careerContainer.getChildCount();

        for (int i = 0; i < count; i++) {

            View row = careerContainer.getChildAt(i);

            ImageButton addBtn = row.findViewById(R.id.button_add_career);

            ImageButton rmBtn  = row.findViewById(R.id.button_remove_career);



            if (addBtn != null) addBtn.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);

            if (rmBtn  != null) rmBtn.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

        }

    }



    private void fetchCareers() {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listCareers().enqueue(new Callback<List<IdName>>() {

            @Override

            public void onResponse(Call<List<IdName>> call, Response<List<IdName>> response) {

                if (!isAdded()) return;



                if (response.isSuccessful() && response.body() != null) {

                    careers.clear();

                    careers.add(new IdName(0, "Select Career")); // placeholder

                    careers.addAll(response.body());

                    careerAdapter.notifyDataSetChanged();



                    // Attach/re-attach to all current career spinners

                    for (int i = 0; i < careerContainer.getChildCount(); i++) {

                        View r = careerContainer.getChildAt(i);

                        Spinner sp = r.findViewById(R.id.spinner_career);

                        if (sp != null) {

                            sp.setAdapter(careerAdapter);

                            sp.setSelection(0);

                        }

                    }

                } else {

                    Toast.makeText(getContext(), "Failed to load careers", Toast.LENGTH_SHORT).show();

                }

            }



            @Override

            public void onFailure(Call<List<IdName>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    // ---------- Universities (unchanged) ----------



    private void addUniversityRow(@Nullable View previousRow) {

        final View row = inflater.inflate(R.layout.university_offering_course_row, uniContainer, false);



        final ImageButton addBtn = row.findViewById(R.id.button_add_uni);

        final ImageButton rmBtn  = row.findViewById(R.id.button_remove_uni);

        final Spinner spinner    = row.findViewById(R.id.spinner_uni);



        if (uniAdapter != null) spinner.setAdapter(uniAdapter);



        addBtn.setOnClickListener(v -> {

            addBtn.setVisibility(View.GONE);

            addUniversityRow(row);

            updateUniRowButtons();

        });



        rmBtn.setOnClickListener(v -> {

            uniContainer.removeView(row);

            updateUniRowButtons();

        });



        if (previousRow == null && uniContainer.getChildCount() == 0) {

            rmBtn.setVisibility(View.GONE);

        }



        uniContainer.addView(row);

        updateUniRowButtons();

    }



    private void updateUniRowButtons() {

        int count = uniContainer.getChildCount();

        for (int i = 0; i < count; i++) {

            View row = uniContainer.getChildAt(i);

            ImageButton addBtn = row.findViewById(R.id.button_add_uni);

            ImageButton rmBtn  = row.findViewById(R.id.button_remove_uni);



            if (addBtn != null) addBtn.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);

            if (rmBtn  != null) rmBtn.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

        }

    }



    private void fetchUniversitiesAndAttach() {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listUniversities().enqueue(new Callback<List<IdName>>() {

            @Override

            public void onResponse(Call<List<IdName>> call, Response<List<IdName>> response) {

                if (!isAdded()) return;



                if (response.isSuccessful() && response.body() != null) {

                    universities.clear();

                    universities.add(new IdName(0, "Select University"));

                    universities.addAll(response.body());

                    uniAdapter.notifyDataSetChanged();



                    for (int i = 0; i < uniContainer.getChildCount(); i++) {

                        View row = uniContainer.getChildAt(i);

                        Spinner sp = row.findViewById(R.id.spinner_uni);

                        if (sp != null) sp.setAdapter(uniAdapter);

                    }

                } else {

                    Toast.makeText(getContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();

                }

            }



            @Override

            public void onFailure(Call<List<IdName>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    private void addBursaryRow(@Nullable View previousRow) {

        final View row = inflater.inflate(R.layout.bursary_link_container_row, bursaryContainer, false);

        final ImageButton addBtn = row.findViewById(R.id.button_add_link);

        final ImageButton rmBtn  = row.findViewById(R.id.button_remove_link);

        final EditText etLink    = row.findViewById(R.id.et_bursary_link);



        addBtn.setOnClickListener(v -> {

            addBtn.setVisibility(View.GONE);

            addBursaryRow(row);

            updateBursaryRowButtons();

        });



        rmBtn.setOnClickListener(v -> {

            bursaryContainer.removeView(row);

            updateBursaryRowButtons();

        });



        if (previousRow == null && bursaryContainer.getChildCount() == 0) {

            rmBtn.setVisibility(View.GONE);

        }



        bursaryContainer.addView(row);

        updateBursaryRowButtons();

    }



    private void updateBursaryRowButtons() {

        int count = bursaryContainer.getChildCount();

        for (int i = 0; i < count; i++) {

            View row = bursaryContainer.getChildAt(i);

            ImageButton addBtn = row.findViewById(R.id.button_add_link);

            ImageButton rmBtn  = row.findViewById(R.id.button_remove_link);



            if (addBtn != null) addBtn.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);

            if (rmBtn  != null) rmBtn.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

        }

    }



    // ---------- Save ----------



    private void onSaveCourse() {

        if (etCourseCode == null || etDegreeType == null || etCourseName == null) {

            Toast.makeText(getContext(), "Missing course fields", Toast.LENGTH_LONG).show();

            return;

        }



        String courseCode = safe(etCourseCode);

        String degreeType = safe(etDegreeType);

        String courseName = safe(etCourseName);



        if (TextUtils.isEmpty(courseCode)) { etCourseCode.setError("Required"); return; }

        if (TextUtils.isEmpty(degreeType)) { etDegreeType.setError("Required"); return; }

        if (TextUtils.isEmpty(courseName)) { etCourseName.setError("Required"); return; }



        // Universities -> unique ids

        LinkedHashSet<Integer> uniIdsSet = new LinkedHashSet<>();

        for (int i = 0; i < uniContainer.getChildCount(); i++) {

            View row = uniContainer.getChildAt(i);

            Spinner sp = row.findViewById(R.id.spinner_uni);

            if (sp != null && sp.getSelectedItem() instanceof IdName) {

                IdName sel = (IdName) sp.getSelectedItem();

                if (sel.id > 0) uniIdsSet.add(sel.id);

            }

        }

        if (uniIdsSet.isEmpty()) {

            Toast.makeText(getContext(), "Please select at least one university", Toast.LENGTH_SHORT).show();

            return;

        }

        List<Integer> uniIds = new ArrayList<>(uniIdsSet);



        // Careers -> unique ids (can be 1..n; you can enforce >0 if you want)

        LinkedHashSet<Integer> careerIdsSet = new LinkedHashSet<>();

        for (int i = 0; i < careerContainer.getChildCount(); i++) {

            View row = careerContainer.getChildAt(i);

            Spinner sp = row.findViewById(R.id.spinner_career);

            if (sp != null && sp.getSelectedItem() instanceof IdName) {

                IdName sel = (IdName) sp.getSelectedItem();

                if (sel.id > 0) careerIdsSet.add(sel.id);

            }

        }

        // If you want to force at least one career, uncomment:

        // if (careerIdsSet.isEmpty()) {

        //     Toast.makeText(getContext(), "Please select at least one career", Toast.LENGTH_SHORT).show();

        //     return;

        // }

        List<Integer> careerIds = new ArrayList<>(careerIdsSet);



        // Bursary links

        List<String> bursaryLinks = new ArrayList<>();

        for (int i = 0; i < bursaryContainer.getChildCount(); i++) {

            View row = bursaryContainer.getChildAt(i);

            EditText et = row.findViewById(R.id.et_bursary_link);

            if (et != null) {

                String link = safe(et);

                if (!TextUtils.isEmpty(link)) bursaryLinks.add(link);

            }

        }



        // Build request

        CreateCourseRequest body = new CreateCourseRequest();

        body.courseCode   = courseCode;

        body.degreeType   = degreeType;

        body.courseName   = courseName;

        body.uniIds       = uniIds;

        body.careerIds    = careerIds;     // NEW

        body.bursaryLinks = bursaryLinks;



        // Send

        btnSaveCourse.setEnabled(false);

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.createCourse(body).enqueue(new Callback<ApiResponse>() {

            @Override

            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                btnSaveCourse.setEnabled(true);

                if (!isAdded()) return;



                try {

                    if (resp.isSuccessful() && resp.body() != null && resp.body().ok) {

                        int courseId = resp.body().getInsertedCourseId();

                        Toast.makeText(getContext(), "Course saved! ID: " + courseId, Toast.LENGTH_LONG).show();

                        resetForm();

                        // ✅ Show confirmation popup after successful save

                        try {

                            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.conf_course_option_created, null, false);



                            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                                    .setView(dialogView)
                                    .setCancelable(true)
                                    .create();

                            if (dialog.getWindow() != null) {
                                dialog.getWindow().setBackgroundDrawable(
                                        new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

                                );

                            }

                            View exitBtn = dialogView.findViewById(R.id.btn_exit);

                            if (exitBtn != null) {

                                exitBtn.setOnClickListener(v2 -> dialog.dismiss());
                            }

                            dialog.show();

                        } catch (Exception ignored) {}
                    } else {
                        String errorBody = "";
                        try {

                            errorBody = resp.errorBody() != null ? resp.errorBody().string() : "No error body";

                        } catch (IOException e) {

                            errorBody = "Error reading error body: " + e.getMessage();

                        }

                        String msg = resp.body() != null ? resp.body().message : "Server error: " + errorBody;

                        Toast.makeText(getContext(), "Save failed: " + msg, Toast.LENGTH_LONG).show();

                    }

                } catch (Exception e) {

                    Toast.makeText(getContext(), "Error processing response: " + e.getMessage(), Toast.LENGTH_LONG).show();

                    e.printStackTrace();

                }

            }



            @Override

            public void onFailure(Call<ApiResponse> call, Throwable t) {

                btnSaveCourse.setEnabled(true);

                if (!isAdded()) return;



                if (call.isCanceled()) {

                    Toast.makeText(getContext(), "Request was canceled", Toast.LENGTH_SHORT).show();

                    return;

                }

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

                t.printStackTrace();

            }

        });

    }



    private void resetForm() {

        etCourseCode.setText("");

        etDegreeType.setText("");

        etCourseName.setText("");



        // reset uni rows

        uniContainer.removeAllViews();

        addUniversityRow(null);

        View firstUniRow = uniContainer.getChildAt(0);

        if (firstUniRow != null) {

            Spinner sp = firstUniRow.findViewById(R.id.spinner_uni);

            if (sp != null && uniAdapter != null) sp.setAdapter(uniAdapter);

        }

        updateUniRowButtons();



        // reset career rows

        careerContainer.removeAllViews();

        addCareerRow(null);

        // reattach adapter

        View firstCareerRow = careerContainer.getChildAt(0);

        if (firstCareerRow != null) {

            Spinner spc = firstCareerRow.findViewById(R.id.spinner_career);

            if (spc != null && careerAdapter != null) {

                spc.setAdapter(careerAdapter);

                spc.setSelection(0);

            }

        }

        updateCareerRowButtons();



        // reset bursary rows

        bursaryContainer.removeAllViews();

        addBursaryRow(null);

        updateBursaryRowButtons();

    }



    private String safe(EditText et) {

        return et.getText() == null ? "" : et.getText().toString().trim();

    }

}