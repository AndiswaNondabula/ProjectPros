package com.example.careerpath;



import android.content.Context;

import android.content.Intent;

import android.content.SharedPreferences;

import android.os.Bundle;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ImageButton;
import android.widget.ImageView;

import android.widget.TextView;

import android.widget.Button;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.widget.AppCompatButton;

import androidx.fragment.app.Fragment;



import org.json.JSONException;

import org.json.JSONObject;



public class HomePageFragment extends Fragment {



    private ArcTextView welcomeText;



    // ---- Added from HomeActivity ----

    private String username;

    private int lastAPSScore  = -1;

    private int lastQuizScore = -1;



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_home, container, false);

    }



    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);



        // ------ Your existing controls (kept) ------

        AppCompatButton btnUpdateMarks    = view.findViewById(R.id.button_update_marks);

        AppCompatButton btnTakeQuiz       = view.findViewById(R.id.button_take_quiz);

        AppCompatButton btnSubmitMarks    = view.findViewById(R.id.button_submit_marks);

        AppCompatButton btnCareersCourses = view.findViewById(R.id.careers_courses);

        ImageView       btnLogout         = view.findViewById(R.id.btn_logout);


        welcomeText = view.findViewById(R.id.arcWelcome);



        // ------ New optional controls mirrored from HomeActivity (null-safe) ------

        Button btnViewAPS   = view.findViewById(R.id.button_APS_report);

        Button btnViewQuiz  = view.findViewById(R.id.button_Quiz_report);

        Button btnCareersAndCoursesAlt = view.findViewById(R.id.careers_courses); // if you use a different id in layout



        // Username from session (used by both old + new flows)

        username = getCurrentUsername(requireContext());



        // --- Your existing navigation logic (unchanged) ---

        if (btnUpdateMarks != null) {

            btnUpdateMarks.setOnClickListener(v -> {

                String u = getCurrentUsername(requireContext());

                UpdateMarksFragment updateFragment = new UpdateMarksFragment();

                Bundle bundle = new Bundle();

                bundle.putString("USER_ID_KEY", u);

                updateFragment.setArguments(bundle);

                navigate(updateFragment);

            });

        }



        if (btnTakeQuiz != null) {

            btnTakeQuiz.setOnClickListener(v -> {

                // You used QuizStartActivity in the fragment, keep that
                Intent intent = new Intent(requireContext(), QuizStartActivity.class);
                startActivity(intent);

            });

        }



        if (btnSubmitMarks != null) {

            btnSubmitMarks.setOnClickListener(v -> {

                String u = getCurrentUsername(requireContext());
                SubmitMarksFragment submitFragment = new SubmitMarksFragment();
                Bundle bundle = new Bundle();
                bundle.putString("USER_ID_KEY", u);
                submitFragment.setArguments(bundle);
                navigate(submitFragment);

            });

        }

        if (btnCareersCourses != null) {

            btnCareersCourses.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Start the activity
                    Intent intent = new Intent(getActivity(), CareersAndCoursesActivity.class);
                    startActivity(intent);
                }
            });

        }



        if (btnLogout != null) {

            btnLogout.setOnClickListener(v -> {

                SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                prefs.edit().clear().apply();
                Intent intent = new Intent(requireActivity(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

            });

        }



        // Welcome arc text
        String name = (username == null || username.trim().isEmpty()) ? "Student" : username;

        if (welcomeText != null) {
            welcomeText.setText("WELCOME, " + name.toUpperCase());
        }

        // ====== NEW: embed the three “summary” fragments (null-safe) ======

        // If your fragment_home has these containers, we will load/refresh them.
        boolean hasApsContainer    = view.findViewById(R.id.aps_fragment_container)   != null;
        boolean hasQuizContainer   = view.findViewById(R.id.quiz_fragment_container)  != null;
        boolean hasCareerContainer = view.findViewById(R.id.career_fragment_container)!= null;

        if (hasApsContainer || hasQuizContainer || hasCareerContainer) {

            loadDefaultFragments(hasApsContainer, hasQuizContainer, hasCareerContainer);

            // Kick off data fetches (null-safe inside methods)
            fetchApsReportForFragments();
            fetchQuizReportForFragments();

        }



        // ====== NEW: popup buttons (APS/Quiz) — only if present in layout ======

        if (btnViewAPS != null) {

            btnViewAPS.setOnClickListener(v -> fetchApsReportPopup());

        }

        if (btnViewQuiz != null) {

            btnViewQuiz.setOnClickListener(v -> fetchQuizReportPopup());

        }



        // Optional alt careers button id from activity; keep original if you already have it

        if (btnCareersAndCoursesAlt != null) {

            btnCareersAndCoursesAlt.setOnClickListener(v ->

                    startActivity(new Intent(requireContext(), CareersAndCoursesActivity.class)));

        }

        ImageButton btnProfile = view.findViewById(R.id.btn_profile);

        if (btnProfile != null) {

            btnProfile.setOnClickListener(v -> {

                if (getActivity() instanceof MainActivity) {

                    // If you still want to restrict to students only, uncomment:

//              if (((MainActivity) getActivity()).isStudent()) {

                    ((MainActivity) getActivity()).showFragment(new ProfileFragment(), true);

//              } else {

//                  Toast.makeText(getContext(), "Profile is for students only", Toast.LENGTH_SHORT).show();

//              }

                }

            });

        }

        // Career options -> open ViewAllCoursesActivity
        androidx.appcompat.widget.AppCompatButton btnCareerOptions = view.findViewById(R.id.button_career_options);

        btnCareerOptions.setOnClickListener(v -> {
                String u = getCurrentUsername(requireContext());
                ViewChosenCareersFragment viewCCF = new ViewChosenCareersFragment();
                Bundle bundle = new Bundle();
                bundle.putString("USER_ID_KEY", u);
                viewCCF.setArguments(bundle);
                navigate(viewCCF);
        });

    }



    // ---------- Helpers (unchanged behavior for your top-level navigation) ----------

    private void navigate(@NonNull Fragment target) {

        requireActivity().getSupportFragmentManager()

                .beginTransaction()

                .replace(R.id.nav_host_fragment, target)

                .addToBackStack(null)

                .commit();

    }



    public static String getCurrentUsername(Context ctx) {

        SharedPreferences prefs = ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        return prefs.getString("username", "");

    }



    // =================== NEW: “Activity” features ported to Fragment ===================



    /** Load default “Oops!” fragments, but only into containers that exist. */

    private void loadDefaultFragments(boolean hasAps, boolean hasQuiz, boolean hasCareer) {

        var tx = getChildFragmentManager().beginTransaction();
        if (hasAps)    tx.replace(R.id.aps_fragment_container,    ApsReportFragment.newInstance(-1));
        if (hasQuiz)   tx.replace(R.id.quiz_fragment_container,   QuizReportFragment.newInstance(-1));
        if (hasCareer) tx.replace(R.id.career_fragment_container, SuggestCareerFragment.newInstance(-1, -1));

        tx.commit();

    }



    /** Update the career suggestion card using the latest scores (if container exists). */

    private void updateCareerFragment(int apsScore, int quizScore) {

        lastAPSScore  = apsScore;

        lastQuizScore = quizScore;



        View root = getView();

        if (root == null) return;

        if (root.findViewById(R.id.career_fragment_container) == null) return;



        getChildFragmentManager().beginTransaction()

                .replace(R.id.career_fragment_container,

                        SuggestCareerFragment.newInstance(apsScore, quizScore))

                .commit();

    }



    /** Fetch APS summary for the small card containers. */


    private void fetchApsReportForFragments() {

        if (username == null || username.isEmpty()) return;



        apiHandler.getAPSReport(requireContext(), username, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                try {

                    JSONObject json = new JSONObject(response);

                    if ("success".equals(json.optString("status"))) {

                        int totalAPS = json.getInt("totalAPS");

                        lastAPSScore = totalAPS;



                        View root = getView();

                        if (root != null && root.findViewById(R.id.aps_fragment_container) != null) {

                            getChildFragmentManager().beginTransaction()

                                    .replace(R.id.aps_fragment_container, ApsReportFragment.newInstance(totalAPS))

                                    .commit();

                        }

                        updateCareerFragment(totalAPS, lastQuizScore);

                    }

                } catch (JSONException ignore) {}

            }

            @Override public void onError(String error) { /* optional */ }

        });

    }



    /** Fetch Quiz summary for the small card containers. */

    private void fetchQuizReportForFragments() {

        if (username == null || username.isEmpty()) return;



        apiHandler.getQuizReport(requireContext(), username, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                try {

                    JSONObject json = new JSONObject(response);

                    if ("success".equals(json.optString("status"))) {

                        JSONObject report = json.getJSONObject("report");

                        int score = report.getInt("score");

                        lastQuizScore = score;



                        View root = getView();

                        if (root != null && root.findViewById(R.id.quiz_fragment_container) != null) {

                            getChildFragmentManager().beginTransaction()

                                    .replace(R.id.quiz_fragment_container, QuizReportFragment.newInstance(score))

                                    .commit();

                        }

                        updateCareerFragment(lastAPSScore, score);

                    }

                } catch (JSONException ignore) {}

            }

            @Override public void onError(String error) { /* optional */ }

        });

    }



    /** Click → fetch APS and show popup dialog with full text. */

    private void fetchApsReportPopup() {

        if (username == null || username.isEmpty()) {

            Toast.makeText(requireContext(), "No username found. Please log in again.", Toast.LENGTH_SHORT).show();

            return;

        }

        apiHandler.getAPSReport(requireContext(), username, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                try {

                    JSONObject json = new JSONObject(response);

                    if ("success".equals(json.optString("status"))) {

                        int totalAPS = json.getInt("totalAPS");

                        String report = json.getString("report");



                        // Update small card & career

                        View root = getView();

                        if (root != null && root.findViewById(R.id.aps_fragment_container) != null) {

                            getChildFragmentManager().beginTransaction()

                                    .replace(R.id.aps_fragment_container, ApsReportFragment.newInstance(totalAPS))

                                    .commit();

                        }

                        updateCareerFragment(totalAPS, lastQuizScore);



                        showApsDialog(totalAPS, report);

                    } else {

                        Toast.makeText(requireContext(), json.optString("message","Failed to fetch APS"), Toast.LENGTH_LONG).show();

                    }

                } catch (JSONException e) {

                    Toast.makeText(requireContext(), "Error parsing APS report", Toast.LENGTH_SHORT).show();

                }

            }

            @Override public void onError(String error) {

                Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }



    /** Click → fetch Quiz and show popup dialog with full text. */

    private void fetchQuizReportPopup() {

        if (username == null || username.isEmpty()) {

            Toast.makeText(requireContext(), "No username found. Please log in again.", Toast.LENGTH_SHORT).show();

            return;

        }

        apiHandler.getQuizReport(requireContext(), username, new apiHandler.ApiCallback() {

            @Override public void onSuccess(String response) {

                try {

                    JSONObject json = new JSONObject(response);

                    if ("success".equals(json.optString("status"))) {

                        JSONObject report = json.getJSONObject("report");

                        int score = report.getInt("score");

                        lastQuizScore = score;



                        // Update small card & career

                        View root = getView();

                        if (root != null && root.findViewById(R.id.quiz_fragment_container) != null) {

                            getChildFragmentManager().beginTransaction()

                                    .replace(R.id.quiz_fragment_container, QuizReportFragment.newInstance(score))

                                    .commit();

                        }

                        updateCareerFragment(lastAPSScore, score);



                        showQuizReportDialog(

                                report.optString("quizTitle","Quiz"),

                                score,

                                report.optString("completionDate",""),

                                report.optString("reportText","")

                        );

                    } else {

                        Toast.makeText(requireContext(), json.optString("message","Failed to fetch quiz"), Toast.LENGTH_LONG).show();

                    }

                } catch (JSONException e) {

                    Toast.makeText(requireContext(), "Error parsing quiz report", Toast.LENGTH_SHORT).show();

                }

            }

            @Override public void onError(String error) {

                Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();

            }

        });

    }



    // ----- Dialogs copied from Activity (context-safe for a Fragment) -----

    private void showApsDialog(int apsScore, String reportText) {

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        View dialogView = inflater.inflate(R.layout.aps_popup, null);

        TextView tvScore   = dialogView.findViewById(R.id.tvApsScore);
        TextView tvMessage = dialogView.findViewById(R.id.tvApsMessage);
        Button   btnClose  = dialogView.findViewById(R.id.btnClosePopup);

        tvScore.setText("APS Score: " + apsScore);
        tvMessage.setText(reportText);

        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setView(dialogView).create();

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

    }



    private void showQuizReportDialog(String title, int score, String date, String reportText) {

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View dialogView = inflater.inflate(R.layout.quiz_popup, null);
        TextView tvTitle  = dialogView.findViewById(R.id.tvQuizTitle);
        TextView tvReport = dialogView.findViewById(R.id.tvQuizMessage);
        Button   btnClose = dialogView.findViewById(R.id.btnClosePopup);

        tvTitle.setText(title);
        tvReport.setText(reportText);

        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setView(dialogView).create();

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

    }

}