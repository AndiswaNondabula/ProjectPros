package com.example.careerpath;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import org.jspecify.annotations.Nullable;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomePageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomePageFragment extends Fragment {

    private ArcTextView welcomeText;
    private String userName = "JOSH";



    public static HomePageFragment newInstance(String param1, String param2) {
        HomePageFragment fragment = new HomePageFragment();

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);


        //Fetch users actual name from database
        AppCompatButton submitMarksButton = view.findViewById(R.id.button_update_marks);
        AppCompatButton updateMarksButton = view.findViewById(R.id.button_update_marks);
        AppCompatButton takeQuizButton = view.findViewById(R.id.button_view_career_options);
        AppCompatButton submitButton = view.findViewById(R.id.button_take_quiz);

        submitMarksButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.submitMarksFragment)
        );

        updateMarksButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.updateMarksFragment)
        );

        takeQuizButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.createQuizFragment)
        );

        submitButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.submitMarksFragment)
        );

        welcomeText = view.findViewById(R.id.arcWelcome);


        setWelcomeText(userName);
        return view;
    }

    public void setWelcomeText(String name){
        if(welcomeText != null && name != null){
            String baseText = "";
            String welcomeMessage = "WELCOME, " + name.toUpperCase();
            welcomeText.setText(welcomeMessage);
        }
    }
}