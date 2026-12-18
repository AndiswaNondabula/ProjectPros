package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuestionNumber, tvQuestionText;
    private RadioGroup rgAnswers;
    private Button btnPrevious, btnNext, btnSubmit;

    private List<Question> questions;
    private int[] userAnswers;
    private int currentQuestionIndex = 0;
    private String currentUsername;
    private int quizID = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quiz_activity);

        initializeViews();

        currentUsername = LoginFragment.getCurrentUsername(this);

        // Load questions from QuizManager
        loadQuestionsFromQuizManager();
    }

    private void initializeViews() {
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        rgAnswers = findViewById(R.id.rgQuizAnswers);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Set up radio group listener to enable buttons when answer is selected
        rgAnswers.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                saveCurrentAnswer();
                updateButtonStates();
            }
        });

        btnPrevious.setOnClickListener(v -> showPreviousQuestion());
        btnNext.setOnClickListener(v -> showNextQuestion());
        btnSubmit.setOnClickListener(v -> submitQuiz());
    }

    /**
     * Loads quiz questions from QuizManager
     */

    // ... (rest of your imports and class unchanged)

    /**
     * Loads quiz questions from QuizManager
     */
    private void loadQuestionsFromQuizManager() {
        JSONArray questionArray = QuizManager.getInstance().getQuestions();
        Log.d("QUIZ_DEBUG", "QuizManager.getQuestions() returned: " + (questionArray != null ? questionArray.length() : "null"));

        questions = new ArrayList<>();
        if (questionArray != null && questionArray.length() > 0) {
            try {
                for (int i = 0; i < questionArray.length(); i++) {
                    JSONObject questionObj = questionArray.getJSONObject(i);
                    Question question = new Question(
                            questionObj.getInt("questionID"),
                            questionObj.getString("questionText"),
                            questionObj.getString("traitMeasured")
                    );
                    questions.add(question);
                }

                Log.d("QUIZ_DEBUG", "Successfully parsed " + questions.size() + " questions");

                // Debug: Print first few questions to verify
                for (int i = 0; i < Math.min(3, questions.size()); i++) {
                    Log.d("QUIZ_DEBUG", "Q" + (i+1) + " ID: " + questions.get(i).getId() + ", Text: " + questions.get(i).getText());
                }

            } catch (JSONException e) {
                Log.e("QUIZ_DEBUG", "Error parsing JSONArray to Questions", e);
                // Don't fallback; show error
                Toast.makeText(this, "Parse error: " + e.getMessage() + ". Check logs.", Toast.LENGTH_LONG).show();
                finish(); // Return to start
                return;
            }
        } else {
            Log.e("QUIZ_DEBUG", "No questions in QuizManager (null or empty). API likely failed.");
            Toast.makeText(this, "No questions loaded. Check internet and return to start.", Toast.LENGTH_LONG).show();
            // Optional fallback for testing (uncomment to use samples):
            // loadFallbackQuestions();
            // But better to force retry:
            Intent intent = new Intent(this, QuizStartActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        if (questions.size() != 20) {
            Log.w("QUIZ_DEBUG", "Warning: Expected 20 questions, got " + questions.size());
            Toast.makeText(this, "Loaded " + questions.size() + " questions (expected 20).", Toast.LENGTH_LONG).show();
        }

        userAnswers = new int[questions.size()];
        Arrays.fill(userAnswers, -1);

        // Display the first question
        displayQuestion(currentQuestionIndex);
    }

    private void loadFallbackQuestions() {
        // Fallback for offline testing only - uncomment if needed
        questions = new ArrayList<>();
        for (int i = 21; i <= 40; i++) {
            questions.add(new Question(i,
                    "Question " + (i-20) + ": This is a sample question about career preferences and personality traits. Do you agree with this statement?",
                    "Trait" + ((i % 5) + 1)));
        }
        Log.d("QUIZ_DEBUG", "Loaded fallback questions (for testing only)");
        Toast.makeText(this, "Using fallback questions (real data failed).", Toast.LENGTH_LONG).show();
        userAnswers = new int[questions.size()];
        Arrays.fill(userAnswers, -1);
        displayQuestion(currentQuestionIndex);
    }

    /**
     * Displays the current question and updates button visibility.
     */
    private void displayQuestion(int questionIndex) {
        if (questions == null || questions.isEmpty()) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show();
            return;
        }

        if (questionIndex < 0 || questionIndex >= questions.size()) {
            return;
        }

        Question currentQuestion = questions.get(questionIndex);
        currentQuestionIndex = questionIndex;

        // Update question display
        tvQuestionNumber.setText("Question " + (questionIndex + 1) + " of " + questions.size());
        tvQuestionText.setText(currentQuestion.getText());

        // Debug: Check if text is being set
        Log.d("QUIZ_DEBUG", "Displaying Q" + (questionIndex + 1) + " ID: " + currentQuestion.getId() + ", Text: " + currentQuestion.getText());

        // Load previous answer if exists
        if (userAnswers[questionIndex] != -1) {
            selectRadioButton(userAnswers[questionIndex]);
        } else {
            rgAnswers.clearCheck();
        }

        updateButtonStates();
    }

    private void selectRadioButton(int answerValue) {
        rgAnswers.clearCheck(); // Ensure previous selection is cleared
        int radioId = -1;
        switch (answerValue) {
            case 1:
                radioId = R.id.rbStronglyAgree;
                break;
            case 2:
                radioId = R.id.rbAgree;
                break;
            case 3:
                radioId = R.id.rbNeutral;
                break;
            case 4:
                radioId = R.id.rbDisagree;
                break;
            case 5:
                radioId = R.id.rbStronglyDisagree;
                break;
        }
        if (radioId != -1) {
            rgAnswers.check(radioId); // Check the radio button by its ID
        }
    }




    private void updateButtonStates() {
        // Handle Previous button
        if (currentQuestionIndex == 0) {
            btnPrevious.setVisibility(View.GONE);
        } else {
            btnPrevious.setVisibility(View.VISIBLE);
            btnPrevious.setEnabled(true);
        }

        // Handle Next/Submit buttons
        boolean hasAnswer = userAnswers[currentQuestionIndex] != -1;

        if (currentQuestionIndex == questions.size() - 1) {
            // Last question - show Submit, hide Next
            btnNext.setVisibility(View.GONE);
            btnSubmit.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(hasAnswer);
        } else {
            // Not last question - show Next, hide Submit
            btnNext.setVisibility(View.VISIBLE);
            btnSubmit.setVisibility(View.GONE);
            btnNext.setEnabled(hasAnswer);
        }

        Log.d("QUIZ_DEBUG", "Button states - HasAnswer: " + hasAnswer + ", CurrentIndex: " + currentQuestionIndex);
    }



    private int getSelectedAnswer() {
        int selectedId = rgAnswers.getCheckedRadioButtonId();
        if (selectedId == R.id.rbStronglyAgree) return 5;
        if (selectedId == R.id.rbAgree) return 4;
        if (selectedId == R.id.rbNeutral) return 3;
        if (selectedId == R.id.rbDisagree) return 2;
        if (selectedId == R.id.rbStronglyDisagree) return 1;
        return -1;
    }

    private void saveCurrentAnswer() {
        int answer = getSelectedAnswer();
        if (answer != -1) {
            userAnswers[currentQuestionIndex] = answer;
            Log.d("QUIZ_DEBUG", "Saved answer for question " + (currentQuestionIndex + 1) + ": " + answer);
        }
    }

    private void showPreviousQuestion() {
        saveCurrentAnswer();
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            displayQuestion(currentQuestionIndex);
        }
    }

    private void showNextQuestion() {
        saveCurrentAnswer();

        // Validate current question is answered
        if (rgAnswers.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select an answer before continuing", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            displayQuestion(currentQuestionIndex);
        }
    }

    private void submitQuiz() {
        saveCurrentAnswer();

        // Ensure all questions are answered
        for (int i = 0; i < userAnswers.length; i++) {
            if (userAnswers[i] == -1) {
                Toast.makeText(this, "Please answer question " + (i + 1), Toast.LENGTH_SHORT).show();
                currentQuestionIndex = i;
                displayQuestion(currentQuestionIndex);
                return;
            }
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting quiz...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        try {
            JSONArray answersArray = new JSONArray();
            for (int i = 0; i < questions.size(); i++) {
                JSONObject answer = new JSONObject();
                answer.put("questionID", questions.get(i).getId());
                answer.put("answerValue", userAnswers[i]);
                answersArray.put(answer);
            }

            apiHandler.submitQuiz(this, currentUsername, quizID, answersArray, new apiHandler.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    progressDialog.dismiss();
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getString("status").equals("success")) {
                            int attemptNo = jsonResponse.getInt("attemptNo");
                            int reportID = jsonResponse.getInt("reportID");

                            Intent intent = new Intent(QuizActivity.this, QuizCompletionActivity.class);
                            intent.putExtra("attemptNo", attemptNo);
                            intent.putExtra("reportID", reportID);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(QuizActivity.this, "Submission failed: " + jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(QuizActivity.this, "Error reading server response", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    progressDialog.dismiss();
                    Toast.makeText(QuizActivity.this, "Error submitting quiz: " + error, Toast.LENGTH_LONG).show();
                }
            });

        } catch (JSONException e) {
            progressDialog.dismiss();
            Toast.makeText(this, "Error preparing submission data", Toast.LENGTH_SHORT).show();
        }
    }
}



// Simple Question model
class Question {
    private int id;
    private String text;
    private String trait;

    public Question(int id, String text, String trait) {
        this.id = id;
        this.text = text;
        this.trait = trait;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getTrait() {
        return trait;
    }
}