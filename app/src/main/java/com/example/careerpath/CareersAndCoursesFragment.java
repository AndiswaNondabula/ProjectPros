package com.example.careerpath;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.AppCompatButton;

public class CareersAndCoursesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.careers_and_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppCompatButton chooseCareersBtn = view.findViewById(R.id.choose_careers_btn);
        chooseCareersBtn.setOnClickListener(v -> {
            startActivity(new Intent(requireActivity(), CareerChoiceStartActivity.class));
        });

        AppCompatButton viewChosenCareersBtn = view.findViewById(R.id.view_chosen_careers_btn);
        viewChosenCareersBtn.setOnClickListener(v -> {
            startActivity(new Intent(requireActivity(), ViewChosenCareersActivity.class));
        });
    }
}
