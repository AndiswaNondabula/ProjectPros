package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class QuizStartActivity extends AppCompatActivity {
    private androidx.appcompat.widget.AppCompatButton btnStartQuiz;
    private String currentUsername;
    private boolean questionsLoaded = false;
    private int retryCount = 0;
    private static final int MAX_RETRIES = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.take_quiz);

        currentUsername = LoginFragment.getCurrentUsername(this);
        btnStartQuiz = findViewById(R.id.startQuizButton);
        btnStartQuiz.setEnabled(false); // Disable until loaded
        btnStartQuiz.setText("Loading Quiz...");

        btnStartQuiz.setOnClickListener(v -> {
            if (questionsLoaded) {
                Intent intent = new Intent(QuizStartActivity.this, QuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(QuizStartActivity.this, "Questions still loading. Retrying...", Toast.LENGTH_SHORT).show();
                loadQuizQuestions(); // Retry
            }
        });

        loadQuizQuestions();
    }

    private void loadQuizQuestions() {
        if (retryCount > MAX_RETRIES) {
            Toast.makeText(this, "Failed to load after retries. Check internet/server.", Toast.LENGTH_LONG).show();
            return;
        }
        retryCount++;

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading quiz questions... (Attempt " + retryCount + ")");
        progressDialog.setCancelable(false);
        progressDialog.show();

        apiHandler.getQuizQuestions(this, 1, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                Log.d("QuizStart", "API Response: " + response); // Log full response
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.getString("status").equals("success")) {
                        JSONArray questions = jsonResponse.getJSONArray("questions");
                        Log.d("QuizStart", "Parsed JSONArray length: " + questions.length()); // Log count
                        if (questions.length() > 0) { // Stricter: Only if non-empty
                            QuizManager.getInstance().setQuestions(questions);
                            questionsLoaded = true;
                            btnStartQuiz.setEnabled(true);
                            btnStartQuiz.setText("Start Quiz");
                            Toast.makeText(QuizStartActivity.this,
                                    "Loaded " + questions.length() + " questions successfully!",
                                    Toast.LENGTH_SHORT).show();

                            // Debug: Log first question text
                            try {
                                JSONObject firstQ = questions.getJSONObject(0);
                                Log.d("QuizStart", "First question text: " + firstQ.getString("questionText"));
                            } catch (JSONException e) {
                                Log.e("QuizStart", "Error logging first question", e);
                            }
                        } else {
                            throw new JSONException("Empty questions array from server");
                        }
                    } else {
                        String msg = jsonResponse.optString("message", "Unknown server error");
                        Log.e("QuizStart", "Server error: " + msg);
                        throw new JSONException(msg);
                    }
                } catch (JSONException e) {
                    Log.e("QuizStart", "JSON Parsing Error: " + e.getMessage(), e);
                    Toast.makeText(QuizStartActivity.this, "Error parsing quiz data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    loadMockQuestions(); // Fallback to mock on parse error
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Log.e("QuizStart", "API Error (Attempt " + retryCount + "): " + error);
                Toast.makeText(QuizStartActivity.this, "Error loading quiz: " + error + ". Retrying...", Toast.LENGTH_LONG).show();
                if (retryCount <= MAX_RETRIES) {
                    loadQuizQuestions(); // Auto-retry
                } else {
                    loadMockQuestions(); // Final fallback
                }
            }
        });
    }

    private void loadMockQuestions() {
        try {
            JSONArray mockQuestions = new JSONArray();
            for (int i = 1; i <= 20; i++) {
                JSONObject question = new JSONObject();
                question.put("questionID", i);
                question.put("questionText", "Mock Question " + i + ": Do you enjoy solving problems?"); // Different text for distinction
                question.put("traitMeasured", "MockTrait" + i);
                mockQuestions.put(question);
            }
            QuizManager.getInstance().setQuestions(mockQuestions);
            questionsLoaded = true;
            btnStartQuiz.setEnabled(true);
            btnStartQuiz.setText("Start Quiz");
            Toast.makeText(this, "Loaded mock questions for testing (real load failed)", Toast.LENGTH_LONG).show();
            Log.d("QuizStart", "Loaded mock questions");
        } catch (JSONException e) {
            Log.e("QuizStart", "Error creating mock questions", e);
            Toast.makeText(this, "Error creating mock questions: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}