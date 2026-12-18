package com.example.careerpath;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.example.careerpath.QuizStartActivity;
import com.example.careerpath.R;
import com.example.careerpath.apiHandler;

import org.json.JSONException;
import org.json.JSONObject;

public class QuizCompletionActivity extends AppCompatActivity {
    private TextView tvCompletionMessage, tvAttemptNumber;
    private Button btnDeleteAttempt, btnHompage;
    private int reportID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_completion);

        tvCompletionMessage = findViewById(R.id.tvCompletionMessage);
        tvAttemptNumber = findViewById(R.id.tvAttemptNumber);
        btnDeleteAttempt = findViewById(R.id.btnDeleteAttempt);
        btnHompage = findViewById(R.id.backHome);

        int attemptNo = getIntent().getIntExtra("attemptNo", 1);
        reportID = getIntent().getIntExtra("reportID", -1);

        tvCompletionMessage.setText("You have completed the quiz! Please navigate back to the home page to view your Quiz Report.");
        tvAttemptNumber.setText("Quiz attempt no.: " + attemptNo);

        btnDeleteAttempt.setOnClickListener(v -> showDeleteConfirmation());
        btnHompage.setOnClickListener(v -> navigateToHome());
    }

    private void showDeleteConfirmation() {

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.delete_quiz_attempt_prompt);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

            );
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        androidx.appcompat.widget.AppCompatButton btnYes = dialog.findViewById(R.id.popup_btn_yes);
        androidx.appcompat.widget.AppCompatButton btnCancel = dialog.findViewById(R.id.popup_btn_cancel);

        if (btnYes != null) {
            btnYes.setOnClickListener(v -> {
                dialog.dismiss();
                deleteQuizAttempt(); // ✅ delete the quiz attempt
            });
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                dialog.dismiss(); // ✅ terminate the action
            });
        }
        dialog.show();

    }

    private void deleteQuizAttempt() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Deleting attempt...");
        progressDialog.show();

        apiHandler.deleteQuizAttempt(this, reportID, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    if(jsonResponse.getString("status").equals("success")) {
                        Toast.makeText(QuizCompletionActivity.this, "Attempt deleted successfully", Toast.LENGTH_SHORT).show();
                        navigateToQuizStart();
                    }
                } catch (JSONException e) {
                    Toast.makeText(QuizCompletionActivity.this, "Error deleting attempt", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Toast.makeText(QuizCompletionActivity.this, "Delete error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToQuizStart() {
        Intent intent = new Intent(this, QuizStartActivity.class);
        startActivity(intent);
        finish();
    }
    private void navigateToHome() {
        Intent intent = new Intent(this, MainActivity.class); // MainActivity hosts HomePageFragment
        intent.putExtra("openFragment", "home");             // tells MainActivity which fragment to load
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }


}