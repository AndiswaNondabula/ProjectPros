package com.example.careerpath;



import android.content.Context;

import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;
import android.widget.TextView;


public class AdminHomePage extends Fragment {
    // Key for the admin display name passed to this fragment
    public static final String ARG_ADMIN_NAME = "ADMIN_NAME";
    private String adminName = "Admin"; // default fallback

    public AdminHomePage() {
    }



    /** Factory method if you want to pass the name when creating the fragment */

    public static AdminHomePage newInstance(String adminName) {
        AdminHomePage fragment = new AdminHomePage();
        Bundle args = new Bundle();
        args.putString(ARG_ADMIN_NAME, adminName);
        fragment.setArguments(args);
        return fragment;
    }



    @Override

    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        // 1) Prefer argument if provided (e.g., from login flow)
        if (getArguments() != null) {

            String fromArgs = getArguments().getString(ARG_ADMIN_NAME);
            if (fromArgs != null && !fromArgs.trim().isEmpty()) {
                adminName = fromArgs;
            }

        }

        // 2) Optional fallback to SharedPreferences if you store it there
        //    (e.g., saved at login)
        if (adminName == null || adminName.trim().isEmpty()) {
            String spName = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE).getString("display_name", null);
            if (spName != null && !spName.trim().isEmpty()) {
                adminName = spName;
            } else {
                adminName = "Admin";
            }

        }

    }



    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home_page, container, false);
        ArcTextView welcomeText = view.findViewById(R.id.arcWelcome);
        Typeface poppins = ResourcesCompat.getFont(requireContext(), R.font.poppins_extrabold);
        String adminName = "Admin";
        View createUniBtn = view.findViewById(R.id.btn_create_uni_opt);

        if(getArguments() != null){
            adminName = getArguments().getString(ARG_ADMIN_NAME, "Admin");
        }

        welcomeText.setText(("WELCOME, " + adminName).toUpperCase());
        welcomeText.setTextSize(100f);
        welcomeText.setTextColorInt(android.graphics.Color.parseColor("#ffbc49"));
        welcomeText.setTypeface(poppins);
        welcomeText.setRadiusDp(300f);
        //welcomeText.setVisibility(View.VISIBLE);
        //welcomeText.bringToFront();
        //welcomeText.invalidate();
        createUniBtn.setOnClickListener(v->{
            requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.adminHomePage, new CreateUniversityOptionsFragment()).addToBackStack(null).commit();

        });

        View createQuizBtn = view.findViewById(R.id.button_take_quiz);
        createQuizBtn.setOnClickListener(v->{
            NavHostFragment.findNavController(AdminHomePage.this).navigate(R.id.action_adminHomePage_to_createQuizFragment);
        });


        View deleteUniBtn = view.findViewById(R.id.btn_delete_uni);
        deleteUniBtn.setOnClickListener(v->{
            NavHostFragment.findNavController(AdminHomePage.this).navigate(R.id.action_adminHomePage_to_deleteUniversityOption);
        });

        View btnCreateCourse = view.findViewById(R.id.btn_create_course_opt);
        btnCreateCourse.setOnClickListener(v->{
            requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.adminHomePage, new CreateCourseOptionFragment()).addToBackStack(null).commit();
        });

        View btnCreateCourseRequirement = view.findViewById(R.id.btn_create_course_req);
        btnCreateCourseRequirement.setOnClickListener(v->{
            requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.main_fragment_container, new CreateUniversityRequirements()).addToBackStack(null).commit();
        });

        View btnCreateCareer = view.findViewById(R.id.btn_create_career);
        btnCreateCareer.setOnClickListener(v->{
            // Use Navigation Component instead of FragmentTransaction
            NavHostFragment.findNavController(AdminHomePage.this)
                    .navigate(R.id.action_adminHomePage_to_createCareerOptionFragment);
        });

        return view;

    }



    @Override

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Find your ArcTextView in the layout
        ArcTextView arc = view.findViewById(R.id.arcWelcome);
        // Set dynamic text (uppercased to match your mock)
        arc.setText(("WELCOME, " + adminName).toUpperCase());
        // Optional: fine‑tune size/curve after layout
        arc.post(() -> {
            // 24sp in px
            float textSizePx = getResources().getDisplayMetrics().scaledDensity * 40f;
            arc.setTextSizePx(textSizePx);
            // Optionally adjust radius if your ArcTextView exposes it
            // arc.setRadiusDp(160f);
            // arc.invalidate();
        });

    }

}