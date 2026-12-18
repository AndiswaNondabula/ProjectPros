package com.example.careerpath;



import android.content.Context;

import android.content.Intent;

import android.content.SharedPreferences;

import android.graphics.Typeface;

import android.os.Bundle;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.core.content.res.ResourcesCompat;

import androidx.fragment.app.Fragment;



import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ImageView;



public class AdminHomePage extends Fragment {



    public static final String ARG_ADMIN_NAME = "ADMIN_NAME";

    private String adminName = "Admin"; // fallback



    public AdminHomePage() {}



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



        if (getArguments() != null) {

            String fromArgs = getArguments().getString(ARG_ADMIN_NAME);

            if (fromArgs != null && !fromArgs.trim().isEmpty()) {

                adminName = fromArgs;

            }

        }



        if (adminName == null || adminName.trim().isEmpty()) {

            String spName = requireContext()

                    .getSharedPreferences("auth", Context.MODE_PRIVATE)

                    .getString("display_name", null);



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

        welcomeText.setText(("WELCOME, " + adminName).toUpperCase());

        welcomeText.setTextSize(35f);

        welcomeText.setTextColorInt(android.graphics.Color.parseColor("#ffbc49"));

        welcomeText.setTypeface(poppins);
        welcomeText.setTranslationY(90f);
        welcomeText.setRadiusDp(300f);

        view.findViewById(R.id.btn_update_course_req).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment, new UpdateUniversityRequirementsFragment())
                        .addToBackStack(null)
                        .commit()
        );



        // All fragment transactions now use the correct ID: nav_host_fragment

        view.findViewById(R.id.button_take_quiz).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new CreateQuizFragment())

                        .addToBackStack(null)

                        .commit()

        );



        view.findViewById(R.id.btn_delete_uni).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new DeleteUniversityOption())

                        .addToBackStack(null)

                        .commit()

        );



        view.findViewById(R.id.btn_create_course_opt).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new CreateCourseOptionFragment())

                        .addToBackStack(null)

                        .commit()

        );



        view.findViewById(R.id.btn_create_course_req).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new CreateUniversityRequirements())

                        .addToBackStack(null)

                        .commit()

        );



        view.findViewById(R.id.btn_create_uni_opt).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new CreateUniversityOptionsFragment())

                        .addToBackStack(null)

                        .commit()

        );



        view.findViewById(R.id.btn_create_career).setOnClickListener(v ->

                requireActivity().getSupportFragmentManager().beginTransaction()

                        .replace(R.id.nav_host_fragment, new CreateCareer())

                        .addToBackStack(null)

                        .commit()

        );

        view.findViewById(R.id.btn_delete_course_opt).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment, new DeleteCourseOptionFragment())
                        .addToBackStack(null)
                        .commit()
        );



        // Logout

        ImageView logoutButton = view.findViewById(R.id.btn_logout_admin);

        logoutButton.setOnClickListener(v -> {

            SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

            prefs.edit().clear().apply();



            Intent intent = new Intent(requireActivity(), MainActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

        });



        return view;

    }

}