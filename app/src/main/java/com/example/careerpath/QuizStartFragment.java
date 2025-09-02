package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class QuizStartFragment extends Fragment {
    private androidx.appcompat.widget.AppCompatButton btnStartQuiz;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.take_quiz, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUsername = LoginFragment.getCurrentUsername(requireContext());
        btnStartQuiz = view.findViewById(R.id.startQuizButton);

        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), QuizFragment.class);
            intent.putExtra("currentQuestion", 0);
            startActivity(intent);
        });

        loadQuizQuestions();
    }

    private void loadQuizQuestions() {
        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Loading quiz...");
        progressDialog.show();

        apiHandler.getQuizQuestions(requireContext(), 1, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if(jsonResponse.getString("status").equals("success")) {
                        JSONArray questions = jsonResponse.getJSONArray("questions");
                        QuizManager.getInstance().setQuestions(questions);
                    }
                } catch (JSONException e) {
                    Toast.makeText(requireContext(), "Error loading quiz", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}