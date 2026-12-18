package com.example.careerpath;



import android.app.AlertDialog;

import android.os.Bundle;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ArrayAdapter;

import android.widget.RadioButton;

import android.widget.Spinner;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;



import java.util.ArrayList;

import java.util.HashMap;

import java.util.List;

import java.util.Map;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class DeleteCourseOptionFragment extends Fragment {



    private Spinner spCourse, spUniversity;

    private RadioButton rbSystem, rbUni;

    private View deleteBtn, universityBlock;



    private ArrayAdapter<Course> courseAdapter;

    private ArrayAdapter<IdName> uniAdapter;



    private final List<Course>   courseList = new ArrayList<>();

    private final List<IdName>   uniList    = new ArrayList<>();



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater,

                             @Nullable ViewGroup container,

                             @Nullable Bundle savedInstanceState) {



        View v = inflater.inflate(R.layout.fragment_delete_course_option, container, false);



        spCourse      = v.findViewById(R.id.spinner_course_code);

        spUniversity  = v.findViewById(R.id.spinner_university);

        rbSystem      = v.findViewById(R.id.radioButton_system);

        rbUni         = v.findViewById(R.id.radioButton_uni);

        deleteBtn     = v.findViewById(R.id.delete_button);



        // Parent wrapper of the university spinner (to dim/disable the whole block)

        universityBlock = (View) spUniversity.getParent();



        // Adapters

        courseAdapter = new ArrayAdapter<>(requireContext(),

                android.R.layout.simple_spinner_item, courseList);

        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spCourse.setAdapter(courseAdapter);



        uniAdapter = new ArrayAdapter<>(requireContext(),

                android.R.layout.simple_spinner_item, uniList);

        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spUniversity.setAdapter(uniAdapter);



        // Initial state

        rbSystem.setChecked(true);

        setUniversityEnabled(false);



        // Wire radios

        rbSystem.setOnCheckedChangeListener((btn, checked) -> {

            if (checked) {

                setUniversityEnabled(false);

                // Clear university spinner if switching back to System

                resetUniversitySpinner();

            }

        });



        rbUni.setOnCheckedChangeListener((btn, checked) -> {

            if (checked) {

                setUniversityEnabled(true);

                // If a course is already selected, fetch the matching universities now

                Course c = getSelectedCourse();

                if (c != null && c.getId() > 0) {

                    fetchUniversitiesForCourse(c.getId());

                } else {

                    resetUniversitySpinner();

                }

            }

        });



        // When a course is picked, refresh universities (only when "University" radio is selected)

        spCourse.setOnItemSelectedListener(new SimpleOnItemSelectedListener(() -> {

            if (rbUni.isChecked()) {

                Course c = getSelectedCourse();

                if (c != null && c.getId() > 0) {

                    fetchUniversitiesForCourse(c.getId());

                } else {

                    resetUniversitySpinner();

                }

            }

        }));



        // Delete button

        deleteBtn.setOnClickListener(v1 -> onDelete());



        // Load courses

        fetchCourses();



        return v;

    }



    // ---------------------- UI helpers ----------------------



    private void setUniversityEnabled(boolean enabled) {

        universityBlock.setEnabled(enabled);

        spUniversity.setEnabled(enabled);

        universityBlock.setAlpha(enabled ? 1f : 0.45f);

    }



    private void resetUniversitySpinner() {

        uniAdapter.clear();

        uniAdapter.add(new IdName(0, "Select University"));

        uniAdapter.notifyDataSetChanged();

        spUniversity.setSelection(0);

    }



    private @Nullable Course getSelectedCourse() {

        Object o = spCourse.getSelectedItem();

        return (o instanceof Course) ? (Course) o : null;

    }



    private @Nullable IdName getSelectedUniversity() {

        Object o = spUniversity.getSelectedItem();

        return (o instanceof IdName) ? (IdName) o : null;

    }



    private void resetForm() {

        // Reset course spinner to placeholder

        if (courseAdapter.getCount() > 0) spCourse.setSelection(0);



        // Reset radios to System (default)

        rbSystem.setChecked(true);

        rbUni.setChecked(false);



        // Reset university spinner and disable it

        resetUniversitySpinner();

        setUniversityEnabled(false);

    }



    // ---------------------- Actions ----------------------



    private void onDelete() {

        Course course = getSelectedCourse();
        if (course == null || course.getId() == 0) {
            Toast.makeText(getContext(), "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rbSystem.isChecked()) {
            // Delete course everywhere
            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.delete_course_option_prompt, null, false);

            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .setCancelable(true)
                    .create();


            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
                );
            }

            View yesBtn = dialogView.findViewById(R.id.popup_btn_yes);
            View cancelBtn = dialogView.findViewById(R.id.popup_btn_cancel);

            yesBtn.setOnClickListener(vx -> {
                dialog.dismiss();
                callDeleteCourseSystem(course.getId());
            });

            cancelBtn.setOnClickListener(vx -> dialog.dismiss());
            dialog.show();

        } else {
            // Delete course only from a specific university
            IdName uni = getSelectedUniversity();
            if (uni == null || uni.id == 0) {
                Toast.makeText(getContext(), "Please select a university", Toast.LENGTH_SHORT).show();
                return;
            }

            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.delete_course_option_prompt, null, false);
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .setCancelable(true)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
                );
            }

            View yesBtn = dialogView.findViewById(R.id.popup_btn_yes);
            View cancelBtn = dialogView.findViewById(R.id.popup_btn_cancel);

            yesBtn.setOnClickListener(vx -> {
                dialog.dismiss();
                callDeleteCourseFromUniversity(course.getId(), uni.id);

            });

            cancelBtn.setOnClickListener(vx -> dialog.dismiss());
            dialog.show();

        }

    }



    // ---------------------- Network ----------------------



    private void fetchCourses() {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listCourses().enqueue(new Callback<List<Course>>() {

            @Override public void onResponse(Call<List<Course>> call, Response<List<Course>> resp) {

                if (!isAdded()) return;

                courseAdapter.clear();

                courseAdapter.add(new Course(0, "Select Course", "Select Course"));

                if (resp.isSuccessful() && resp.body() != null) {

                    courseAdapter.addAll(resp.body());

                }

                courseAdapter.notifyDataSetChanged();

                spCourse.setSelection(0);

                // Reset universities list since course changed to placeholder

                resetUniversitySpinner();

            }

            @Override public void onFailure(Call<List<Course>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    private void fetchUniversitiesForCourse(int courseId) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.listUniversitiesForCourse(courseId).enqueue(new Callback<List<IdName>>() {

            @Override public void onResponse(Call<List<IdName>> call, Response<List<IdName>> resp) {

                if (!isAdded()) return;

                uniAdapter.clear();

                uniAdapter.add(new IdName(0, "Select University"));

                if (resp.isSuccessful() && resp.body() != null) {

                    uniAdapter.addAll(resp.body());

                }

                uniAdapter.notifyDataSetChanged();

                spUniversity.setSelection(0);

            }

            @Override public void onFailure(Call<List<IdName>> call, Throwable t) {

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    private void callDeleteCourseSystem(int courseId) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        Map<String, Integer> body = new HashMap<>();

        body.put("courseID", courseId);

        deleteBtn.setEnabled(false);



        api.deleteCourse(body).enqueue(new Callback<ApiResponse>() {

            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                deleteBtn.setEnabled(true);

                if (!isAdded()) return;



                if (resp.isSuccessful() && resp.body() != null && resp.body().ok) {

                    Toast.makeText(getContext(), "Course deleted from system", Toast.LENGTH_SHORT).show();

                    // Refresh courses and fully reset form

                    fetchCourses();

                    resetForm();

                } else {

                    String msg = (resp.body() != null) ? resp.body().message : "Server error";

                    Toast.makeText(getContext(), "Delete failed: " + msg, Toast.LENGTH_LONG).show();

                }

            }

            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {

                deleteBtn.setEnabled(true);

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    private void callDeleteCourseFromUniversity(int courseId, int uniId) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        Map<String, Integer> body = new HashMap<>();

        body.put("courseID", courseId);

        body.put("uniID", uniId);

        deleteBtn.setEnabled(false);



        api.deleteCourseFromUniversity(body).enqueue(new Callback<ApiResponse>() {

            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                deleteBtn.setEnabled(true);

                if (!isAdded()) return;



                if (resp.isSuccessful() && resp.body() != null && resp.body().ok) {

                    Toast.makeText(getContext(), "Course removed from university", Toast.LENGTH_SHORT).show();

                    // Refresh the filtered university list (the removed uni should disappear)

                    fetchUniversitiesForCourse(courseId);

                    // Optionally also reset selection to avoid lingering stale selection

                    spUniversity.setSelection(0);

                } else {

                    String msg = (resp.body() != null) ? resp.body().message : "Server error";

                    Toast.makeText(getContext(), "Delete failed: " + msg, Toast.LENGTH_LONG).show();

                }

            }

            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {

                deleteBtn.setEnabled(true);

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    // Small helper to avoid verbose OnItemSelectedListener

    private static class SimpleOnItemSelectedListener implements android.widget.AdapterView.OnItemSelectedListener {

        private final Runnable onSelected;

        SimpleOnItemSelectedListener(Runnable onSelected) { this.onSelected = onSelected; }

        @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) { onSelected.run(); }

        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}

    }

}