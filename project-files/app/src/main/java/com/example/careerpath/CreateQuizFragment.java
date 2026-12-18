package com.example.careerpath;

import android.os.Bundle;

import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CreateQuizFragment extends Fragment {
    private int quizId=2;
    private int questionCount=0;
    private AppCompatButton saveBtn;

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
        View questionCard = inflater.inflate(R.layout.question_section, questionContainer, false);


        // Add initial question
        addQuestionCard(inflater);

        // Set up Cancel and Save buttons
        // in onCreateView(...)

        view.findViewById(R.id.button_cancel).setOnClickListener(v -> {
            try {
                // Works when this fragment is hosted by a NavHostFragment
                NavHostFragment.findNavController(CreateQuizFragment.this).popBackStack();
            } catch (IllegalStateException e) {
                // Fallback when there is no NavController on this view hierarchy
                getParentFragmentManager().popBackStack();

            }

        });

        // Set up Save button
        saveBtn = view.findViewById(R.id.button_save);

        saveBtn.setOnClickListener(v -> onSaveQuiz());

        return view;

    }

    private void onSaveQuiz() {

        List<QuizQuestionPayload> payload = new ArrayList<>();
        boolean valid = true;
        for (int i = 0; i < questionContainer.getChildCount(); i++) {
            View card = questionContainer.getChildAt(i);
            EditText questionEt = card.findViewById(R.id.editText_question);
            Spinner traitSp = card.findViewById(R.id.spinner_trait);

            if (questionEt == null || traitSp == null) continue;

            String qText = questionEt.getText() != null ? questionEt.getText().toString().trim() : "";
            String trait = traitSp.getSelectedItem() != null ? traitSp.getSelectedItem().toString() : "";

            // enforce values
            if (qText.isEmpty()) {
                questionEt.setError("Question is required");
                valid = false;
            }

            if (traitSp.getSelectedItemPosition() == 0) { // "Select Trait"
                Toast.makeText(getContext(), "Please select a trait for Q" + (i + 1), Toast.LENGTH_SHORT).show();
                valid = false;
            }

            if (!qText.isEmpty() && traitSp.getSelectedItemPosition() != 0) {
                payload.add(new QuizQuestionPayload(qText, trait));
            }

        }



        if (!valid || payload.isEmpty()) {
            Toast.makeText(getContext(), "Please complete all questions.", Toast.LENGTH_SHORT).show();
            return;
        }

        saveBtn.setEnabled(false);
        CreateQuizRequest body = new CreateQuizRequest(quizId, payload);
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);

        api.createQuiz(body).enqueue(new retrofit2.Callback<ApiResponse>() {
            @Override
            public void onResponse(retrofit2.Call<ApiResponse> call, retrofit2.Response<ApiResponse> response) {
                saveBtn.setEnabled(true);
                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    Toast.makeText(getContext(), "Quiz saved! " + (response.body().inserted != null ? response.body().inserted + " questions added." : ""), Toast.LENGTH_LONG).show();

                    // Optional: clear the UI to a single fresh card
                    questionContainer.removeAllViews();
                    questionCount = 0;
                    LayoutInflater inflater = LayoutInflater.from(requireContext());
                    addQuestionCard(inflater);
                    showQuizCreationConfPopup();

                } else {
                    String msg = (response.body() != null ? response.body().message : "Server error");
                    Toast.makeText(getContext(), "Save failed: " + msg, Toast.LENGTH_LONG).show();
                }

            }



            @Override

            public void onFailure(retrofit2.Call<ApiResponse> call, Throwable t) {

                saveBtn.setEnabled(true);

                if (!isAdded()) return;

                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }


    private void addQuestionCard(LayoutInflater inflater) {


        // Inflate the question card layout
        View questionCard = inflater.inflate(R.layout.question_section, questionContainer, false);
        int num = questionContainer.getChildCount();
        // Set question label
        TextView label = questionCard.findViewById(R.id.question_label);
        label.setText("QUESTION " + num);

        Spinner traitSpinner = questionCard.findViewById(R.id.spinner_trait);

        List<String> traits = Arrays.asList(

                "Select Trait",

                "Realistic (Hands-On / Technical)",

                "Investigative (Scientific / Analytical)",

                "Artistic (Creative / Design)",

                "Social (Helping / Teaching)",

                "Enterprising (Business / Leadership)",

                "Conventional (Organized / Detail-Oriented)"

        );

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, traits);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        traitSpinner.setAdapter(adapter);


        // Handle "+" button
        ImageButton addButton = questionCard.findViewById(R.id.button_add_question);
        addButton.setOnClickListener(v -> {

            addButton.setVisibility(View.GONE); // Hide "+" on current card

            addQuestionCard(inflater);          // Add new card
            scrollToBottom();               // Scroll to the last card
        });

        // Handle "−" button

        ImageButton removeButton = questionCard.findViewById(R.id.button_remove_question);

        removeButton.setOnClickListener(v -> {
            questionContainer.removeView(questionCard);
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

    private void showQuizCreationConfPopup() {

        if (!isAdded()) return;



        android.app.Dialog dialog = new android.app.Dialog(requireContext());

        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        dialog.setContentView(R.layout.quiz_creation_conf);  // your XML

        dialog.setCancelable(true);



        // Make background transparent so your rounded card shows nicely

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(

                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

            );

            dialog.getWindow().setLayout(

                    ViewGroup.LayoutParams.MATCH_PARENT,

                    ViewGroup.LayoutParams.WRAP_CONTENT

            );

        }



        // Wire up exit button to dismiss

        ImageButton btnExit = dialog.findViewById(R.id.btn_exit);

        if (btnExit != null) {

            btnExit.setOnClickListener(v -> dialog.dismiss());

        }



        dialog.show();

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



    private void scrollToBottom(){
        ScrollView sv = requireView().findViewById(R.id.form_scroll);
        if(sv!=null){
            sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        }
    }

}