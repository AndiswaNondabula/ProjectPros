package com.example.careerpath;



import android.content.Context;

import android.content.Intent;

import android.content.SharedPreferences;

import android.os.Bundle;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ImageView;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.appcompat.widget.AppCompatButton;

import androidx.fragment.app.Fragment;

import androidx.navigation.Navigation;



public class HomePageFragment extends Fragment {



    private ArcTextView welcomeText;

    private String userName = "JOSH";



    public static HomePageFragment newInstance() {

        return new HomePageFragment();

    }



    @Override

    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);



        AppCompatButton updateMarksButton = view.findViewById(R.id.button_update_marks);

        AppCompatButton takeQuizButton = view.findViewById(R.id.button_take_quiz);

        AppCompatButton submitMarksButton = view.findViewById(R.id.button_submit_marks);



        updateMarksButton.setOnClickListener(v ->

                Navigation.findNavController(view).navigate(R.id.updateMarksFragment)

        );



        submitMarksButton.setOnClickListener(v ->

                Navigation.findNavController(view).navigate(R.id.submitMarksFragment)

        );



        takeQuizButton.setOnClickListener(v ->

                Navigation.findNavController(view).navigate(R.id.takeQuizFragment)  // ✅ FIXED

        );



        ImageView profileIcon = view.findViewById(R.id.profileButton);

        profileIcon.setOnClickListener(v ->

                startActivity(new Intent(requireActivity(), ProfileActivity.class))

        );



        ImageView logoutButton = view.findViewById(R.id.btn_logout);

        logoutButton.setOnClickListener(v -> {

            SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

            SharedPreferences.Editor editor = prefs.edit();

            editor.clear();

            editor.apply();



            Intent intent = new Intent(requireActivity(), MainActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

        });



        welcomeText = view.findViewById(R.id.arcWelcome);

        setWelcomeText(userName);



        return view;

    }



    public void setWelcomeText(String name) {

        if (welcomeText != null && name != null) {

            String welcomeMessage = "WELCOME, " + name.toUpperCase();

            welcomeText.setText(welcomeMessage);

        }

    }

}