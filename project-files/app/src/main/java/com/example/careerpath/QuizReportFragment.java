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

public class QuizReportFragment extends Fragment {

    private static final String ARG_QUIZ_SCORE = "quiz_score";

    private int quizScore; // store user quiz score (-1 if not taken)

    public static QuizReportFragment newInstance(int score) {
        QuizReportFragment fragment = new QuizReportFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_QUIZ_SCORE, score);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.quiz_report_summary, container, false);
        TextView quizText = view.findViewById(R.id.quiz_report_short);

        if (getArguments() != null) {
            quizScore = getArguments().getInt(ARG_QUIZ_SCORE, -1);
        }

        // Dynamically set short message based on score
        if (quizScore == -1) {
            quizText.setText("Oops! First take the quiz to see your report.");
        } else if (quizScore >= 0 && quizScore <= 20) {
            quizText.setText("You are imaginative, a creative thinker!");
        } else if (quizScore <= 40) {
            quizText.setText("You're analytical, a person with precision!");
        } else if (quizScore <= 60) {
            quizText.setText("You're practical and methodical in your approach!");
        } else if (quizScore <= 80) {
            quizText.setText("You have a balanced mind and strong problem-solving skills!");
        } else { // 81 - 100
            quizText.setText("You're a natural leader with great insight!");
        }

        return view;
    }
}

