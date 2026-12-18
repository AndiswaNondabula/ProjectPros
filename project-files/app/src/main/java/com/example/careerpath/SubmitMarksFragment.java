package com.example.careerpath;



import android.content.Context;



import android.graphics.Typeface;



import android.os.Bundle;



import android.util.Log;



import android.view.LayoutInflater;



import android.view.View;



import android.view.ViewGroup;



import android.widget.ArrayAdapter;



import android.widget.EditText;



import android.widget.ImageButton;



import android.widget.LinearLayout;



import android.widget.Spinner;



import android.widget.TextView;



import android.widget.Toast;



import androidx.annotation.NonNull;



import androidx.annotation.Nullable;



import androidx.appcompat.widget.AppCompatButton;



import androidx.core.content.res.ResourcesCompat;



import androidx.fragment.app.Fragment;



import java.util.ArrayList;



import java.util.List;



public class SubmitMarksFragment extends Fragment {


    private static final String TAG = "SubmitMarksFragment";
    private AppCompatButton submitButton;
    private Typeface poppinsFontRegular;
    private Typeface poppinsFontExtraBold;
    private TextView submissionStatusTextView;
    private LinearLayout rowContainer;
    private String currUsername = "";

    public SubmitMarksFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            String userIdFromArgs = getArguments().getString("USER_ID_KEY");
            if (userIdFromArgs != null && !userIdFromArgs.isEmpty()) {
                currUsername = userIdFromArgs;
            }
        }
        if (currUsername == null || currUsername.isEmpty()) {
            Context context = requireContext();

            currUsername = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).getString("username", "");
        }
        Log.d(TAG, "Active username for submission: " + currUsername);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_submit_marks, container, false);
        rowContainer = view.findViewById(R.id.row_container);

        submitButton = view.findViewById(R.id.button_submit);
        submissionStatusTextView = view.findViewById(R.id.text_view_submission_status);
        poppinsFontRegular = ResourcesCompat.getFont(requireContext(), R.font.poppins_regular);
        poppinsFontExtraBold = ResourcesCompat.getFont(requireContext(), R.font.poppins_extrabold);
        TextView headerText = view.findViewById(R.id.header_text_submit_marks);
        if (headerText != null && poppinsFontExtraBold != null) {
            headerText.setTypeface(poppinsFontExtraBold);
        }
        initializeStaticRows(view);

        addRow(true);
        submitButton.setOnClickListener(v -> handleSubmitMarks());
        return view;
    }

    private void initializeStaticRows(View view) {

        int[] rowIds = {R.id.row_1, R.id.row_2, R.id.row_3, R.id.row_4, R.id.row_5, R.id.row_6, R.id.row_7};
        for (int id : rowIds) {

            View rowView = view.findViewById(id);
            wireRow(rowView);
        }

        updatePlusButtonVisibility();

    }


    private void wireRow(View rowView) {
        Spinner spinner = rowView.findViewById(R.id.spinner_subject);

        EditText editText = rowView.findViewById(R.id.edit_mark);
        TextView subjectLabel = rowView.findViewById(R.id.subject_label);
        TextView markLabel = rowView.findViewById(R.id.mark_label);
        ImageButton addButton = rowView.findViewById(R.id.button_add);
        ImageButton removeButton = rowView.findViewById(R.id.button_remove);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(), R.array.subject_list, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        if (poppinsFontRegular != null) {
            subjectLabel.setTypeface(poppinsFontRegular);
            markLabel.setTypeface(poppinsFontRegular);
            editText.setTypeface(poppinsFontRegular);

        }
        if (addButton != null) addButton.setOnClickListener(v -> addRow(true));
        if (removeButton != null) removeButton.setOnClickListener(v -> {
            rowContainer.removeView(rowView);
            updatePlusButtonVisibility();
        });

    }

    private void addRow(boolean showPlusButton) {

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View rowView = inflater.inflate(R.layout.subject_mark_row, rowContainer, false);
        wireRow(rowView);
        int submitIndex = rowContainer.indexOfChild(submitButton);
        if (submitIndex == -1) {
            rowContainer.addView(rowView);
        } else {

            rowContainer.addView(rowView, submitIndex);
        }

        updatePlusButtonVisibility();

 }

private void updatePlusButtonVisibility() {

        List<View> rows = new ArrayList<>();

        for (int i = 0; i < rowContainer.getChildCount(); i++) {
            View child = rowContainer.getChildAt(i);
            if (child.findViewById(R.id.button_add) != null && child.findViewById(R.id.button_remove) != null) {
                rows.add(child);
            }

        }
        int count = rows.size();
        for (int i = 0; i < count; i++) {
            View row = rows.get(i);
            ImageButton addButton = row.findViewById(R.id.button_add);
            ImageButton removeButton = row.findViewById(R.id.button_remove);

            if (addButton != null) addButton.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            if (removeButton != null) removeButton.setVisibility((count >= 7 && i == count - 1) ? View.VISIBLE : View.GONE);
        }
    }


    private void handleSubmitMarks() {
        List<AcademicRecordEntry> entries = new ArrayList<>();

        boolean allInputsValid = true;
        String firstItem = getResources().getStringArray(R.array.subject_list)[0];
        for (int i = 0; i < rowContainer.getChildCount(); i++) {
            View row = rowContainer.getChildAt(i);
            if (row == null) continue;

            Spinner spinner = row.findViewById(R.id.spinner_subject);
            EditText editText = row.findViewById(R.id.edit_mark);
            if (spinner == null || editText == null) continue;
            String subject = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "";

            String markStr = editText.getText() != null ? editText.getText().toString().trim() : "";
            if (subject.isEmpty() || subject.equals(firstItem) || markStr.isEmpty()) continue;

            try {

                int mark = Integer.parseInt(markStr);
                if (mark < 0 || mark > 100) {

                    editText.setError("Enter a value between 0 and 100");
                    allInputsValid = false;
                } else {
                    entries.add(new AcademicRecordEntry(subject, mark));

                }
            } catch (NumberFormatException e) {
                editText.setError("Invalid number");
                allInputsValid = false;
            }
        }

        if (!allInputsValid || entries.isEmpty()) {
            Toast.makeText(getContext(), "Please fix errors or enter at least one valid mark.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currUsername == null || currUsername.isEmpty()) {
            Toast.makeText(getContext(), "Error: User not logged in.", Toast.LENGTH_LONG).show();
            return;

        }
        sendMarksToServer(entries);

}

 private void sendMarksToServer(List<AcademicRecordEntry> entries) {
        SubmitMarksRequest body = new SubmitMarksRequest(currUsername, entries);

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.submitMarks(body).enqueue(new retrofit2.Callback<ApiResponse>() {
            @Override
            public void onResponse(retrofit2.Call<ApiResponse> call, retrofit2.Response<ApiResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    Integer aps = response.body().totalAPS;

                    Toast.makeText(getContext(), "Marks submitted for " + currUsername + (aps != null ? " | APS: " + aps : ""), Toast.LENGTH_LONG).show();
                    // Show confirmation popup (marks submitted)

                    try {

                        android.app.Dialog dialog = new android.app.Dialog(requireContext());

                        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

                        dialog.setContentView(R.layout.conf_popup_marks_submitted); // your layout file name

                        dialog.setCancelable(true);



                        if (dialog.getWindow() != null) {

                            dialog.getWindow().setBackgroundDrawable(

                                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

                            );

                            dialog.getWindow().setLayout(

                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,

                                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT

                            );

                        }



                        // Exit button inside the popup (ensure your XML has @+id/btn_exit)

                        android.widget.ImageButton exitBtn = dialog.findViewById(R.id.btn_exit);

                        if (exitBtn != null) {

                            exitBtn.setOnClickListener(v2 -> dialog.dismiss());

                        }



                        dialog.show();

                    } catch (Exception ignored) {}

                } else {

                    String msg = (response.body() != null ? response.body().message : "Server error");
                    Toast.makeText(getContext(), "Submit failed: " + msg, Toast.LENGTH_LONG).show();
                }

            }

            @Override
            public void onFailure(retrofit2.Call<ApiResponse> call, Throwable t) {

                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }



}


