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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateCourseOptionFragment extends Fragment {



    // Containers for dynamic rows
    private LinearLayout uniContainer;      // @+id/university_offering_course_row (vertical)
    private LinearLayout bursaryContainer;  // @+id/bursary_links_container (vertical)


    // Course fields
    private EditText etCourseCode, etDegreeType, etCourseName;
    private AppCompatButton btnSaveCourse;

    // Spinner data
    private final List<IdName> universities = new ArrayList<>();
    private ArrayAdapter<IdName> uniAdapter;
    private LayoutInflater inflater;
    public CreateCourseOptionFragment() {}



    public static CreateCourseOptionFragment newInstance() {
        return new CreateCourseOptionFragment();
    }



    @Override

    public View onCreateView(@NonNull LayoutInflater inf, ViewGroup container, Bundle savedInstanceState) {
        inflater = inf;
        View view = inf.inflate(R.layout.fragment_create_course_option, container, false);


        return view;
    }



    @Override

    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(root, savedInstanceState);


        // Containers
        uniContainer     = root.findViewById(R.id.university_offering_course_row);
        bursaryContainer = root.findViewById(R.id.bursary_links_container);

        // Course fields
        etCourseCode  = root.findViewById(R.id.et_course_code);
        etDegreeType  = root.findViewById(R.id.et_degree_type);
        etCourseName  = root.findViewById(R.id.et_course_name);
        btnSaveCourse = root.findViewById(R.id.btn_save_course);

        // Initial rows
        addUniversityRow(null);
        addBursaryRow(null);

        updateUniRowButtons();
        updateBursaryRowButtons();

        // Prepare spinner adapter (empty for now; filled after fetch)

        uniAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, universities);
        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Fetch universities for spinners
        fetchUniversitiesAndAttach();

        // Save button
        btnSaveCourse.setOnClickListener(v -> onSaveCourse());

    }


    private void addUniversityRow(@Nullable View previousRow) {

        final View row = inflater.inflate(R.layout.university_offering_course_row, uniContainer, false);

        final ImageButton addBtn = row.findViewById(R.id.button_add_uni);
        final ImageButton rmBtn  = row.findViewById(R.id.button_remove_uni);
        final Spinner spinner    = row.findViewById(R.id.spinner_uni);

        // Attach adapter if already loaded
        if (uniAdapter != null) {
            spinner.setAdapter(uniAdapter);
        }

        addBtn.setOnClickListener(v -> {
            addBtn.setVisibility(View.GONE); // previous row loses '+'
            addUniversityRow(row);           // add new row
            updateUniRowButtons();
        });

        rmBtn.setOnClickListener(v -> {
            uniContainer.removeView(row);
            updateUniRowButtons();
        });

        // If this is the first row, hide remove until there's >1 row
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

            // Only last row shows add '+'
            if (addBtn != null) addBtn.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);

            // Remove is visible if > 1 row; hide if only single row
            if (rmBtn != null) rmBtn.setVisibility(count > 1 ? View.VISIBLE : View.GONE);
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
                    // Placeholder
                    universities.add(new IdName(0, "Select University"));
                    universities.addAll(response.body());
                    uniAdapter.notifyDataSetChanged();

                    // Attach to all current spinners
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
            addBtn.setVisibility(View.GONE); // previous row loses '+'
            addBursaryRow(row);
            updateBursaryRowButtons();
        });



        rmBtn.setOnClickListener(v -> {
            bursaryContainer.removeView(row);
            updateBursaryRowButtons();
        });

        // First row: hide remove until >1 row added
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
            if (rmBtn != null)  rmBtn.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

        }

    }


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



        // Collect unique Uni IDs (id > 0)
        LinkedHashSet<Integer> uniIdsSet = new LinkedHashSet<>();



        for (int i = 0; i < uniContainer.getChildCount(); i++) {

            View row = uniContainer.getChildAt(i);
            Spinner sp = row.findViewById(R.id.spinner_uni);



            if (sp != null && sp.getSelectedItem() instanceof IdName) {

                IdName sel = (IdName) sp.getSelectedItem();
                if (sel.id > 0) {
                    uniIdsSet.add(sel.id);
                }

            }

        }



        if (uniIdsSet.isEmpty()) {

            Toast.makeText(getContext(), "Please select at least one university", Toast.LENGTH_SHORT).show();
            return;

        }

        List<Integer> uniIds = new ArrayList<>(uniIdsSet);



        // Collect bursary links (non-empty)
        List<String> bursaryLinks = new ArrayList<>();

        for (int i = 0; i < bursaryContainer.getChildCount(); i++) {

            View row = bursaryContainer.getChildAt(i);
            EditText et = row.findViewById(R.id.et_bursary_link);

            if (et != null) {
                String link = safe(et);
                if (!TextUtils.isEmpty(link)) {
                    bursaryLinks.add(link);
                }
            }
        }



        // Build request
        CreateCourseRequest body = new CreateCourseRequest();
        body.courseCode   = courseCode;
        body.degreeType   = degreeType;
        body.courseName   = courseName;
        body.uniIds       = uniIds;
        body.bursaryLinks = bursaryLinks;



        // Call API
        btnSaveCourse.setEnabled(false);
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.createCourse(body).enqueue(new Callback<ApiResponse>() {

            @Override

            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                btnSaveCourse.setEnabled(true);

                if (!isAdded()) return;

                if (resp.isSuccessful() && resp.body() != null && resp.body().ok) {

                    Toast.makeText(getContext(), "Course saved!", Toast.LENGTH_LONG).show();
                    resetForm(); // back to 1 uni row + 1 bursary row (empty)

                } else {
                    String msg = resp.body() != null ? resp.body().message : "Server error";
                    Toast.makeText(getContext(), "Save failed: " + msg, Toast.LENGTH_LONG).show();

                }

            }



            @Override

            public void onFailure(Call<ApiResponse> call, Throwable t) {

                btnSaveCourse.setEnabled(true);
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }

        });

    }



    private void resetForm() {

        // Clear fields
        etCourseCode.setText("");
        etDegreeType.setText("");
        etCourseName.setText("");

        // Reset university rows to a single fresh row
        uniContainer.removeAllViews();
        addUniversityRow(null);

        // Ensure the spinner has adapter
        View firstUniRow = uniContainer.getChildAt(0);
        if (firstUniRow != null) {
            Spinner sp = firstUniRow.findViewById(R.id.spinner_uni);
            if (sp != null && uniAdapter != null) sp.setAdapter(uniAdapter);

        }

        updateUniRowButtons();



        // Reset bursary rows to a single fresh row
        bursaryContainer.removeAllViews();
        addBursaryRow(null);
        updateBursaryRowButtons();

    }



    private String safe(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

}