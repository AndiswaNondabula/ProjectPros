package com.example.careerpath;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.careerpath.R;

public class SuggestCareerFragment extends Fragment {

    private static final String ARG_APS_SCORE = "aps_score";
    private static final String ARG_QUIZ_SCORE = "quiz_score";

    private int apsScore;
    private int quizScore;

    public static SuggestCareerFragment newInstance(int apsScore, int quizScore) {
        SuggestCareerFragment fragment = new SuggestCareerFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_APS_SCORE, apsScore);
        args.putInt(ARG_QUIZ_SCORE, quizScore);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.suggested_career_to_pursue, container, false);
        TextView careerText = view.findViewById(R.id.quiz_report_short); // ID in your XML

        if (getArguments() != null) {
            apsScore = getArguments().getInt(ARG_APS_SCORE, -1);
            quizScore = getArguments().getInt(ARG_QUIZ_SCORE, -1);
        }

        String suggestion;

        if (apsScore == -1) {
            suggestion = "Oops! Submit your marks first to see career suggestions.";
        } else if (quizScore == -1) {
            suggestion = "Oops! Take the quiz to get personalized career advice.";
        } else {
            // Combine APS + quiz score for a short career suggestion
            if (apsScore >= 35 && quizScore >= 60) {
                suggestion = "Engineering or IT could be a great fit!";
            } else if (apsScore >= 30 && quizScore >= 40) {
                suggestion = "Consider careers in business or management!";
            } else if (apsScore < 30 && quizScore >= 50) {
                suggestion = "Creative fields like design or media might suit you!";
            } else if (apsScore < 30 && quizScore < 40) {
                suggestion = "Explore vocational programs or practical careers.";
            } else {
                suggestion = "Explore a range of careers based on your interests!";
            }
        }

        careerText.setText(suggestion);
        return view;
    }
}

