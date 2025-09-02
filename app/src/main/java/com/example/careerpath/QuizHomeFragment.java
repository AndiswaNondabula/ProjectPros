package com.example.careerpath;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class QuizHomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.take_quiz, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Remove EdgeToEdge and WindowInsetsCompat code as they're activity-specific
        // These should be handled in the parent activity if needed

        AppCompatButton startBtn = view.findViewById(R.id.startQuizButton);
        startBtn.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.quizFragment);
        });
    }
}