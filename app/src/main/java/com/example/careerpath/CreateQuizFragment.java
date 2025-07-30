package com.example.careerpath;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class CreateQuizFragment extends Fragment {
    private int questionCount =1;
    private LinearLayout questionContainer;

    public CreateQuizFragment() {
        // Required empty public constructor
    }
    public static CreateQuizFragment newInstance(String param1, String param2) {
        CreateQuizFragment fragment = new CreateQuizFragment();
        return fragment;
    }


    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_create_quiz, container, false);
        questionContainer = view.findViewById(R.id.question_container);

        // Add initial question
        addQuestionCard(inflater);

        // Set up Cancel and Save buttons
        view.findViewById(R.id.button_cancel).setOnClickListener(v -> {
            NavHostFragment.findNavController(CreateQuizFragment.this).popBackStack();
        });

        // Set up Save button

        view.findViewById(R.id.button_save).setOnClickListener(v -> {

            boolean isValid = true;

            StringBuilder summary = new StringBuilder();

            for (int i = 0; i < questionContainer.getChildCount(); i++) {

                View questionView = questionContainer.getChildAt(i);
                EditText questionInput = questionView.findViewById(R.id.editText_question);
                Spinner traitSpinner = questionView.findViewById(R.id.spinner_trait);
                RadioGroup optionsGroup = questionView.findViewById(R.id.options_group);

                String questionText = questionInput.getText().toString().trim();
                String trait = traitSpinner.getSelectedItem() != null ? traitSpinner.getSelectedItem().toString() : "";
                int selectedOptionId = optionsGroup.getCheckedRadioButtonId();
                RadioButton selectedOption = selectedOptionId != -1 ? questionView.findViewById(selectedOptionId) : null;

                if (questionText.isEmpty() || trait.isEmpty() || selectedOption == null) {
                    isValid = false;
                    break;
                }

                summary.append("Q").append(i + 1).append(": ").append(questionText)

                        .append("\nTrait: ").append(trait)
                        .append("\nAnswer: ").append(selectedOption.getText().toString()).append("\n\n");
            }

            if (isValid) {
                Log.d("QuizResult", summary.toString());
                Toast.makeText(getContext(), "Quiz saved!", Toast.LENGTH_SHORT).show();
                // You can send the data to a backend or ViewModel here
            } else {
                Toast.makeText(getContext(), "Please complete all questions before saving.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;

    }



    private void addQuestionCard(LayoutInflater inflater) {

        questionCount++;
        // Inflate the question card layout
        View questionCard = inflater.inflate(R.layout.question_section, questionContainer, false);

        // Set question label
        TextView label = questionCard.findViewById(R.id.question_label);
        label.setText("QUESTION " + questionCount);

        // Handle "+" button
        ImageButton addButton = questionCard.findViewById(R.id.button_add_question);
        addButton.setOnClickListener(v -> {

            addButton.setVisibility(View.GONE); // Hide "+" on current card

            addQuestionCard(inflater);          // Add new card

        });

        // Handle "−" button

        ImageButton removeButton = questionCard.findViewById(R.id.button_remove_question);

        removeButton.setOnClickListener(v -> {
            questionContainer.removeView(questionCard);
            questionCount--;
            updateQuestionLabels();
            updateAddButtonVisibility();

        });

        questionContainer.addView(questionCard);
        updateAddButtonVisibility();

    }



    private void updateQuestionLabels() {

        int count = questionContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = questionContainer.getChildAt(i);
            TextView label = child.findViewById(R.id.question_label);

            if (label != null) {
                label.setText("QUESTION " + (i + 1));
            }
        }
    }


    private void updateAddButtonVisibility() {

        int count = questionContainer.getChildCount();

        for (int i = 0; i < count; i++) {
            View card = questionContainer.getChildAt(i);
            ImageButton addBtn = card.findViewById(R.id.button_add_question);
            if (addBtn != null) {
                addBtn.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            }
        }
    }
}