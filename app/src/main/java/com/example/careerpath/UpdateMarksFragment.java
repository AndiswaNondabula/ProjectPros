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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpdateMarksFragment extends Fragment {

    private static final String TAG = "UpdateMarksFragment";
    private AppCompatButton updateButn;
    private Typeface poppinsFontRegular;
    private Typeface poppinsFontExtraBold;
    private TextView submissionStatusTextView;
    private LinearLayout rowContainer;

    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final List<View> staticRowRootViews = new ArrayList<>();
    private final List<Spinner> subjectSpinners = new ArrayList<>();
    private final List<EditText> markEditTexts = new ArrayList<>();

    private String currUserId = "testUser123";

    public UpdateMarksFragment() {}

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
        View view = inflater.inflate(R.layout.fragment_update_marks, container, false);

        rowContainer = view.findViewById(R.id.row_container);
        updateButn = view.findViewById(R.id.button_submit);


        poppinsFontRegular = ResourcesCompat.getFont(requireContext(), R.font.poppins_regular);
        poppinsFontExtraBold = ResourcesCompat.getFont(requireContext(), R.font.poppins_extrabold);

        TextView headerText = view.findViewById(R.id.header_update_marks);
        if (headerText != null && poppinsFontExtraBold != null) {
            headerText.setTypeface(poppinsFontExtraBold);
        }

        initializeStaticRowViews(view);

        updateButn.setOnClickListener(v -> handleUpdateMarks());

        return view;
    }

    private void initializeStaticRowViews(View rootView) {
        int[] rowIncludeIds = {R.id.row_1, R.id.row_2, R.id.row_3, R.id.row_4, R.id.row_5, R.id.row_6, R.id.row_7};

        for (int id : rowIncludeIds) {
            View includedLayout = rootView.findViewById(id);
            if (includedLayout != null) {
                Spinner spinner = includedLayout.findViewById(R.id.spinner_subject);
                EditText editText = includedLayout.findViewById(R.id.edit_mark);

                ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(), R.array.subject_list, android.R.layout.simple_spinner_item);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinner.setAdapter(adapter);

                subjectSpinners.add(spinner);
                markEditTexts.add(editText);
                staticRowRootViews.add(includedLayout);
            }
        }
    }

    private void handleUpdateMarks() {
        List<SubjectMarkEntry> marksToUpdate = new ArrayList<>();
        boolean allInputsValid = true;

        for (int i = 0; i < subjectSpinners.size(); i++) {
            Spinner spinner = subjectSpinners.get(i);
            EditText editText = markEditTexts.get(i);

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
                    marksToUpdate.add(new SubjectMarkEntry(subject, mark));
                }
            } catch (NumberFormatException e) {
                editText.setError("Invalid number");
                allInputsValid = false;
            }
        }

        if (!allInputsValid || marksToUpdate.isEmpty()) {
            Toast.makeText(getContext(), "Please fix errors or enter at least one valid mark.", Toast.LENGTH_SHORT).show();
            return;
        }

        updateMarksInDatabase(marksToUpdate);
    }

    private void updateMarksInDatabase(List<SubjectMarkEntry> marksToUpdate) {
        databaseExecutor.execute(() -> {
            try (Connection conn = DatabaseConnector.connect()) {
                if (conn == null) return;

                try (PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM user_marks WHERE user_id = ?")) {
                    deleteStmt.setString(1, currUserId);
                    deleteStmt.executeUpdate();
                }

                try (PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO user_marks (user_id, subject_name, mark_percentage) VALUES (?, ?, ?);")) {
                    for (SubjectMarkEntry entry : marksToUpdate) {
                        insertStmt.setString(1, currUserId);
                        insertStmt.setString(2, entry.getSubject());
                        insertStmt.setInt(3, entry.getMark());
                        insertStmt.executeUpdate();
                    }
                }

                requireActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Marks updated!", Toast.LENGTH_SHORT).show());

            } catch (SQLException e) {
                Log.e(TAG, "Error updating marks", e);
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
