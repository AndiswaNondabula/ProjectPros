package com.example.careerpath;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import org.json.JSONException;
import org.json.JSONObject;

public class HomePageFragment extends Fragment {

    private ArcTextView welcomeText;

    public static HomePageFragment newInstance() {
        return new HomePageFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Buttons from homepage_buttons.xml
        AppCompatButton submitMarksButton = view.findViewById(R.id.button_submit_marks);
        AppCompatButton updateMarksButton = view.findViewById(R.id.button_update_marks);
        AppCompatButton takeQuizButton   = view.findViewById(R.id.button_take_quiz);
        AppCompatButton careersCourses   = view.findViewById(R.id.careers_courses);

        // --- Navigation handling ---
        submitMarksButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.submitMarksFragment)
        );

        updateMarksButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.updateMarksFragment)
        );

        takeQuizButton.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.takeQuizFragment)
        );


        // --- Profile icon goes to a fragment ---
        ImageView profileIcon = view.findViewById(R.id.profileButton);
        profileIcon.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.ProfileFragment)
        );


        // --- Logout ---
        ImageView logoutButton = view.findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> {
            SharedPreferences prefs = requireContext()
                    .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Kick back to MainActivity (NavHost)
            Intent intent = new Intent(requireActivity(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // --- Welcome text ---
        welcomeText = view.findViewById(R.id.arcWelcome);
        String username = LoginFragment.getCurrentUsername(requireContext());
        setWelcomeText(username);

        return view;
    }

    public void setWelcomeText(String name) {
        if (welcomeText != null && name != null) {
            String welcomeMessage = "WELCOME, " + name.toUpperCase();
            welcomeText.setText(welcomeMessage);
        }
    }

    AppCompatButton apsReportButton = view.findViewById(R.id.button_APS_report);
apsReportButton.setOnClickListener(v ->

    {
        String username = LoginFragment.getCurrentUsername(requireContext());
        apiHandler.getAPSReport(requireContext(), username, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject json = new JSONObject(response);
                    String apsText;
                    if (json.has("aps")) {
                        apsText = "Your APS: " + json.getInt("aps");
                    } else {
                        apsText = "Submit marks so that you can view your APS report";
                    }

                    new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                            .setTitle("APS Report")
                            .setMessage(apsText)
                            .setPositiveButton("OK", null)
                            .show();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Error")
                        .setMessage(error)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    });
    AppCompatButton quizReportButton = view.findViewById(R.id.button_Quiz_report);
quizReportButton.setOnClickListener(v -> {
        String username = LoginFragment.getCurrentUsername(requireContext());
        apiHandler.getQuizReport(requireContext(), username, new apiHandler.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject json = new JSONObject(response);
                    String message;
                    if(json.has("report")) {
                        message = json.getString("report");
                    } else {
                        message = "Take a quiz so that you can view your Quiz report";
                    }

                    new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                            .setTitle("Quiz Report")
                            .setMessage(message)
                            .setPositiveButton("OK", null)
                            .show();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Error")
                        .setMessage(error)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    });

}
