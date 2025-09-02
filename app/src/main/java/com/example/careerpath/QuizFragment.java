package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizFragment extends Fragment {

    private TextView tvQuestionNumber, tvQuestionText;
    private RadioGroup rgAnswers;
    private Button btnPrevious, btnNext;

    private List<Question> questions;
    private int[] userAnswers;
    private int currentQuestionIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.quiz_activity, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        loadQuestionsFromDatabase();
        displayQuestion(currentQuestionIndex);
    }

    private void initializeViews(View view) {
        tvQuestionNumber = view.findViewById(R.id.tvQuestionNumber);
        tvQuestionText = view.findViewById(R.id.tvQuestionText);
        rgAnswers = view.findViewById(R.id.rgQuizAnswers);
        btnPrevious = view.findViewById(R.id.btnPrevious);
        btnNext = view.findViewById(R.id.btnNext);

        btnPrevious.setOnClickListener(v -> showPreviousQuestion());
        btnNext.setOnClickListener(v -> showNextQuestion());
    }

    private void loadQuestionsFromDatabase() {
        // This would come from your API call - example data
        questions = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            questions.add(new Question(i, "Question " + i + " text from database", "Trait" + i));
        }

        userAnswers = new int[questions.size()];
        Arrays.fill(userAnswers, -1);
    }

    private void displayQuestion(int questionIndex) {
        Question currentQuestion = questions.get(questionIndex);

        // Update question text
        tvQuestionNumber.setText("Question " + (questionIndex + 1) + " of " + questions.size());
        tvQuestionText.setText(currentQuestion.getText());

        // Load previous answer if exists
        if (userAnswers[questionIndex] != -1) {
            selectRadioButton(userAnswers[questionIndex]);
        } else {
            rgAnswers.clearCheck();
        }

        // ✅ PROPER BUTTON HANDLING:

        // First question: Hide Previous button
        if (questionIndex == 0) {
            btnPrevious.setVisibility(View.GONE); // Hide completely
        } else {
            btnPrevious.setVisibility(View.VISIBLE); // Show
            btnPrevious.setEnabled(true); // Enable
        }

        // Last question: Change Next to Submit
        if (questionIndex == questions.size() - 1) {
            btnNext.setText("Submit Quiz");
        } else {
            btnNext.setText("Next");
        }

        // Disable Next/Submit if no answer selected (optional)
        // btnNext.setEnabled(getSelectedAnswer() != -1);
    }

    private void selectRadioButton(int answerValue) {
        RadioButton radioButton = null;
        switch(answerValue) {
            case 1: radioButton = requireView().findViewById(R.id.rbStronglyAgree); break;
            case 2: radioButton = requireView().findViewById(R.id.rbAgree); break;
            case 3: radioButton = requireView().findViewById(R.id.rbNeutral); break;
            case 4: radioButton = requireView().findViewById(R.id.rbDisagree); break;
            case 5: radioButton = requireView().findViewById(R.id.rbStronglyDisagree); break;
        }
        if (radioButton != null) {
            radioButton.setChecked(true);
        }
    }

    private int getSelectedAnswer() {
        int selectedId = rgAnswers.getCheckedRadioButtonId();
        if (selectedId == R.id.rbStronglyAgree) return 1;
        if (selectedId == R.id.rbAgree) return 2;
        if (selectedId == R.id.rbNeutral) return 3;
        if (selectedId == R.id.rbDisagree) return 4;
        if (selectedId == R.id.rbStronglyDisagree) return 5;
        return -1;
    }

    private void saveCurrentAnswer() {
        int answer = getSelectedAnswer();
        if (answer != -1) {
            userAnswers[currentQuestionIndex] = answer;
        }
    }

    private void showPreviousQuestion() {
        saveCurrentAnswer();
        currentQuestionIndex--;
        displayQuestion(currentQuestionIndex);
    }

    private void showNextQuestion() {
        saveCurrentAnswer();

        // Validate current question is answered
        if (userAnswers[currentQuestionIndex] == -1) {
            Toast.makeText(requireContext(), "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentQuestionIndex == questions.size() - 1) {
            // Last question - submit quiz
            submitQuiz();
        } else {
            // Go to next question
            currentQuestionIndex++;
            displayQuestion(currentQuestionIndex);
        }
    }

    private void submitQuiz() {
        // Final validation - ensure all questions are answered
        for (int i = 0; i < userAnswers.length; i++) {
            if (userAnswers[i] == -1) {
                Toast.makeText(requireContext(), "Please answer question " + (i + 1), Toast.LENGTH_SHORT).show();
                currentQuestionIndex = i; // Jump to unanswered question
                displayQuestion(currentQuestionIndex);
                return;
            }
        }

        // All questions answered - proceed with submission
        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Submitting quiz...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Prepare answers for API call
        try {
            JSONArray answersArray = new JSONArray();
            for (int i = 0; i < questions.size(); i++) {
                JSONObject answer = new JSONObject();
                answer.put("questionID", questions.get(i).getId());
                answer.put("answerValue", userAnswers[i]);
                answersArray.put(answer);
            }

            String username = LoginFragment.getCurrentUsername(requireContext());
            apiHandler.submitQuiz(requireContext(), username, 1, answersArray, new apiHandler.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    progressDialog.dismiss();
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getString("status").equals("success")) {
                            int attemptNo = jsonResponse.getInt("attemptNo");
                            Intent intent = new Intent(requireActivity(), QuizCompletionFragment.class);
                            intent.putExtra("attemptNo", attemptNo);
                            intent.putExtra("reportID", jsonResponse.getInt("reportID"));
                            startActivity(intent);
                            requireActivity().finish();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(requireContext(), "Error processing submission", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    progressDialog.dismiss();
                    Toast.makeText(requireContext(), "Submission error: " + error, Toast.LENGTH_LONG).show();
                }
            });

        } catch (JSONException e) {
            progressDialog.dismiss();
            Toast.makeText(requireContext(), "Error creating submission data", Toast.LENGTH_SHORT).show();
        }
    }
}

// Simple Question class
class Question {
    private int id;
    private String text;
    private String trait;

    public Question(int id, String text, String trait) {
        this.id = id;
        this.text = text;
        this.trait = trait;
    }

    // Getters
    public String getText() { return text; }
    public String getTrait() { return trait; }
    public int getId() { return id; }
}