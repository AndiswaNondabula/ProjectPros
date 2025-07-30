package com.example.careerpath;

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

import com.example.careerpath.data.db.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubmitMarksFragment extends Fragment {

    private static final String TAG = "SubmitMarksFragment";
    private AppCompatButton submitButton;
    private Typeface poppinsFontRegular;
    private Typeface poppinsFontExtraBold;
    private TextView submissionStatusTextView;
    private LinearLayout rowContainer;

    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private String currUserId = "testUser123";

    public SubmitMarksFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String userIdFromArgs = getArguments().getString("USER_ID_KEY");
            if (userIdFromArgs != null && !userIdFromArgs.isEmpty()) {
                currUserId = userIdFromArgs;
            }
        }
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
            Spinner spinner = rowView.findViewById(R.id.spinner_subject);
            EditText editText = rowView.findViewById(R.id.edit_mark);
            TextView subjectLabel = rowView.findViewById(R.id.subject_label);
            TextView markLabel = rowView.findViewById(R.id.mark_label);
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(), R.array.subject_list, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            if (poppinsFontRegular != null) {
                subjectLabel.setTypeface(poppinsFontRegular);
                markLabel.setTypeface(poppinsFontRegular);
                editText.setTypeface(poppinsFontRegular);
            }
        }
    }

    private void addRow(boolean showPlusButton) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View rowView = inflater.inflate(R.layout.subject_mark_row, rowContainer, false);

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

        addButton.setOnClickListener(v -> addRow(true));
        removeButton.setOnClickListener(v -> {
            rowContainer.removeView(rowView);
            updatePlusButtonVisibility();
        });

        rowContainer.addView(rowView);
        updatePlusButtonVisibility();
    }

    private void updatePlusButtonVisibility() {
        int count = rowContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = rowContainer.getChildAt(i);
            if (row == null) continue;

            ImageButton addButton = row.findViewById(R.id.button_add);
            ImageButton removeButton = row.findViewById(R.id.button_remove);

            if (addButton != null) {
                addButton.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            }
            if (removeButton != null) {
                removeButton.setVisibility(i >= 7 && i == count - 1 ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void handleSubmitMarks() {
        List<SubjectMarkEntry> entries = new ArrayList<>();
        boolean allInputsValid = true;

        for (int i = 0; i < rowContainer.getChildCount(); i++) {
            View row = rowContainer.getChildAt(i);
            if (row == null) continue;

            Spinner spinner = row.findViewById(R.id.spinner_subject);
            EditText editText = row.findViewById(R.id.edit_mark);

            String subject = spinner.getSelectedItem().toString();
            String markStr = editText.getText().toString().trim();

            if (subject.equals(getResources().getStringArray(R.array.subject_list)[0]) || markStr.isEmpty()) {
                continue;
            }

            try {
                int mark = Integer.parseInt(markStr);
                if (mark < 0 || mark > 100) {
                    editText.setError("Enter a value between 0 and 100");
                    allInputsValid = false;
                } else {
                    entries.add(new SubjectMarkEntry(subject, mark));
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

        submitMarksToDatabase(entries);
    }

    private void submitMarksToDatabase(List<SubjectMarkEntry> entries) {
        databaseExecutor.execute(() -> {
            try (Connection conn = DatabaseConnector.connect()) {
                if (conn == null) return;

                try (PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM user_marks WHERE user_id = ?")) {
                    deleteStmt.setString(1, currUserId);
                    deleteStmt.executeUpdate();
                }

                try (PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO user_marks (user_id, subject_name, mark_percentage) VALUES (?, ?, ?);")) {
                    for (SubjectMarkEntry entry : entries) {
                        insertStmt.setString(1, currUserId);
                        insertStmt.setString(2, entry.getSubject());
                        insertStmt.setInt(3, entry.getMark());
                        insertStmt.executeUpdate();
                    }
                }

                requireActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Marks submitted!", Toast.LENGTH_SHORT).show());

            } catch (SQLException e) {
                Log.e(TAG, "Error submitting marks", e);
                requireActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Database error.", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        databaseExecutor.shutdown();
    }
}
