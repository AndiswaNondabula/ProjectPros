package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import org.json.JSONException;
import org.json.JSONObject;

public class QuizCompletionFragment extends Fragment {
    private TextView tvCompletionMessage, tvAttemptNumber;
    private Button btnDeleteAttempt;
    private int reportID;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_quiz_completion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvCompletionMessage = view.findViewById(R.id.tvCompletionMessage);
        tvAttemptNumber = view.findViewById(R.id.tvAttemptNumber);
        btnDeleteAttempt = view.findViewById(R.id.btnDeleteAttempt);

        // Get arguments passed to fragment
        Bundle args = getArguments();
        if (args != null) {
            int attemptNo = args.getInt("attemptNo", 1);
            reportID = args.getInt("reportID", -1);

            tvCompletionMessage.setText("You have completed the quiz! Please navigate back to the home page to view your Quiz Report.");
            tvAttemptNumber.setText("Quiz attempt no.: " + attemptNo);
        }

        btnDeleteAttempt.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Quiz Attempt")
                .setMessage("Are you sure you want to delete this quiz attempt?")
                .setPositiveButton("Yes", (dialog, which) -> deleteQuizAttempt())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteQuizAttempt() {
        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Deleting attempt...");
        progressDialog.show();

        apiHandler.deleteQuizAttempt(requireContext(), reportID, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if(jsonResponse.getString("status").equals("success")) {
                        Toast.makeText(requireContext(), "Attempt deleted successfully", Toast.LENGTH_SHORT).show();
                        navigateToQuizStart();
                    }
                } catch (JSONException e) {
                    Toast.makeText(requireContext(), "Error deleting attempt", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Delete error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToQuizStart() {
        // Replace with fragment navigation instead of activity
        // Example: requireActivity().getSupportFragmentManager().beginTransaction()
        //          .replace(R.id.fragment_container, new QuizStartFragment())
        //          .commit();

        // For now, using activity navigation as in original
        Intent intent = new Intent(requireActivity(), QuizStartFragment.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private void navigateToHome() {
        // Replace with fragment navigation instead of activity
        Intent intent = new Intent(requireActivity(), HomeActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }
}