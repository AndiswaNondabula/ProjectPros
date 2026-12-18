package com.example.careerpath;



import android.app.AlertDialog;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import android.view.*;

import android.widget.*;

import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;

import java.util.*;

import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class DeleteUniversityOption extends Fragment {



    private Spinner spUniversity, spCourse;

    private RadioButton rbSystem, rbUniCourse;

    private View deleteBtn, courseBlock;

    private ArrayAdapter<IdName> uniAdapter;

    private ArrayAdapter<Course> courseAdapter;



    // backing lists

    private List<IdName> uniList = new ArrayList<>();

    private List<Course> courseList = new ArrayList<>();



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {



        View v = inflater.inflate(R.layout.fragment_delete_university_option, container, false);
        spUniversity = v.findViewById(R.id.spinner_university_name);
        spCourse     = v.findViewById(R.id.spinner_course_id);
        rbSystem     = v.findViewById(R.id.radioButton_system);
        rbUniCourse  = v.findViewById(R.id.radioButton_uni_course_option);
        deleteBtn    = v.findViewById(R.id.delete_button);


        // the wrapper that contains the course spinner (used to dim/disable whole block)
        courseBlock  = (View) spCourse.getParent();

        // Adapters
        uniAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, uniList);
        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUniversity.setAdapter(uniAdapter);
        courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCourse.setAdapter(courseAdapter);

        // Initial state
        setCourseEnabled(false);
        rbSystem.setChecked(true);

        // Toggle course section based on radio choice
        rbSystem.setOnCheckedChangeListener((btn, checked) -> { if (checked) setCourseEnabled(false); });
        rbUniCourse.setOnCheckedChangeListener((btn, checked) -> { if (checked) setCourseEnabled(true); });

        // Delete
        // SHOW custom confirmation popup before deleting

        deleteBtn.setOnClickListener(v1 -> {

            IdName uni = getSelectedUni();

            if (uni == null || uni.id == 0) {
                Toast.makeText(getContext(), "Please select a university", Toast.LENGTH_SHORT).show();
                return;
            }

            final boolean deleteWholeSystem = rbSystem.isChecked();
            final Course course = deleteWholeSystem ? null : getSelectedCourse();



            if (!deleteWholeSystem) {

                if (course == null || course.id == 0) {
                    Toast.makeText(getContext(), "Please select a course", Toast.LENGTH_SHORT).show();
                    return;
                }

            }

            // Inflate your custom popup
            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.popup_prompt, null, false);

            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext()).setView(dialogView).setCancelable(true).create();
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            View btnYes = dialogView.findViewById(R.id.popup_btn_yes);
            View btnCancel = dialogView.findViewById(R.id.popup_btn_cancel);



            btnYes.setOnClickListener(x -> {

                if (deleteWholeSystem) {

                    // Delete entire university
                    callDeleteUniversity(uni.id);

                } else {

                    // Remove university from selected course
                    callDeleteFromCourse(uni.id, course.id);

                }

                dialog.dismiss();

            });

            btnCancel.setOnClickListener(x -> dialog.dismiss());
            dialog.show();

        });

        // Load lists
        fetchUniversities();
        fetchCourses();

        return v;

    }



    private void setCourseEnabled(boolean enabled){

        courseBlock.setEnabled(enabled);
        spCourse.setEnabled(enabled);
        courseBlock.setAlpha(enabled ? 1f : 0.45f);

    }



    private @Nullable IdName getSelectedUni(){

        Object o = spUniversity.getSelectedItem();
        return (o instanceof IdName) ? (IdName) o : null;

    }



    private @Nullable Course getSelectedCourse(){

        Object o = spCourse.getSelectedItem();
        return (o instanceof Course) ? (Course) o : null;

    }



    private void onDelete(){

        IdName uni = getSelectedUni();

        if (uni == null){
            Toast.makeText(getContext(), "Please select a university", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rbSystem.isChecked()){

            // Delete entire university
            new AlertDialog.Builder(requireContext()).setTitle("Delete University").setMessage("Delete \"" + uni.name + "\" from the entire system? This will remove related data.").setPositiveButton("Delete", (d, w) -> callDeleteUniversity(uni.id)).setNegativeButton("Cancel", null).show();

        } else {

            // Delete university from one course
            Course course = getSelectedCourse();
            if (course == null){
                Toast.makeText(getContext(), "Please select a course", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(requireContext()).setTitle("Remove from Course").setMessage("Remove \"" + uni.name + "\" from course \"" + course.courseCode + "\"?").setPositiveButton("Remove", (d, w) -> callDeleteFromCourse(uni.id, course.id)).setNegativeButton("Cancel", null).show();

        }



    }



    // --- Network calls ---



    private void fetchUniversities(){

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.listUniversities().enqueue(new Callback<List<IdName>>() {

            @Override public void onResponse(Call<List<IdName>> call, Response<List<IdName>> resp) {

                if (!isAdded()) return;
                if (resp.isSuccessful() && resp.body()!=null){
                    uniAdapter.clear();
                    // add placeholder
                    uniAdapter.add(new IdName(0, "Select University"));
                    uniAdapter.addAll(resp.body());
                    uniAdapter.notifyDataSetChanged();

                } else {

                    Toast.makeText(getContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();

                }

            }



            @Override public void onFailure(Call<List<IdName>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: "+t.getMessage(), Toast.LENGTH_LONG).show();

            }



        });



    }



    private void fetchCourses(){

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.listCourses().enqueue(new Callback<List<Course>>() {
            @Override public void onResponse(Call<List<Course>> call, Response<List<Course>> resp) {

                if (!isAdded()) return;
                if (resp.isSuccessful() && resp.body()!=null){
                    courseAdapter.clear();
                    // add placeholder (id==0 used for validation)
                    courseAdapter.add(new Course(0, "Select Course", "Select Course"));
                    courseAdapter.addAll(resp.body());
                    courseAdapter.notifyDataSetChanged();

                } else {
                    Toast.makeText(getContext(), "Failed to load courses", Toast.LENGTH_SHORT).show();
                }



            }

            @Override public void onFailure(Call<List<Course>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: "+t.getMessage(), Toast.LENGTH_LONG).show();
            }

        });



    }



    private void callDeleteUniversity(int uniID){

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        Map<String,Integer> body = new HashMap<>();
        body.put("uniID", uniID);
        deleteBtn.setEnabled(false);
        api.deleteUniversity(body).enqueue(new Callback<ApiResponse>() {

            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {

                deleteBtn.setEnabled(true);
                if (!isAdded()) return;

                if (resp.isSuccessful() && resp.body()!=null && resp.body().ok){
                    Toast.makeText(getContext(), "University deleted", Toast.LENGTH_SHORT).show();
                    fetchUniversities(); // refresh list

                } else {
                    String msg = resp.body()!=null ? resp.body().message : "Server error";
                    Toast.makeText(getContext(), "Delete failed: "+msg, Toast.LENGTH_LONG).show();
                }



            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                deleteBtn.setEnabled(true);
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: "+t.getMessage(), Toast.LENGTH_LONG).show();

            }



        });



    }



    private void callDeleteFromCourse(int uniID, int courseID){



        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        Map<String,Integer> body = new HashMap<>();

        body.put("uniID", uniID);

        body.put("courseID", courseID);



        deleteBtn.setEnabled(false);



        api.deleteUniversityFromCourse(body).enqueue(new Callback<ApiResponse>() {



            @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {



                deleteBtn.setEnabled(true);



                if (!isAdded()) return;



                if (resp.isSuccessful() && resp.body()!=null && resp.body().ok){

                    Toast.makeText(getContext(), "University removed from course", Toast.LENGTH_SHORT).show();



                } else {

                    String msg = resp.body()!=null ? resp.body().message : "Server error";

                    Toast.makeText(getContext(), "Delete failed: "+msg, Toast.LENGTH_LONG).show();



                }



            }



            @Override public void onFailure(Call<ApiResponse> call, Throwable t) {

                deleteBtn.setEnabled(true);

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: "+t.getMessage(), Toast.LENGTH_LONG).show();

            }



        });



    }



}



