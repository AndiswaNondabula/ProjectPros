package com.example.careerpath;
import android.graphics.Typeface;
import android.os.Bundle;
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
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Response;



public class UpdateMarksFragment extends Fragment {

    private AppCompatButton updateBtn;
    private LinearLayout rowContainer;
    private Typeface poppinsRegular, poppinsBold;
    // Use the actual logged-in user. For now keep your test value:

    private String currUsername;
    public UpdateMarksFragment() { }
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        Bundle args = getArguments();

        if (args != null) {
            String u = args.getString("USER_ID_KEY");
            if (u != null && !u.isEmpty()) currUsername = u;
        }
    }



    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_update_marks, container, false);
        rowContainer   = v.findViewById(R.id.row_container);
        updateBtn      = v.findViewById(R.id.button_submit);  // your Update button id
        poppinsRegular = ResourcesCompat.getFont(requireContext(), R.font.poppins_regular);
        poppinsBold    = ResourcesCompat.getFont(requireContext(), R.font.poppins_extrabold);
        TextView header = v.findViewById(R.id.header_update_marks);
        if (header != null && poppinsBold != null) header.setTypeface(poppinsBold);
        // 1) Start with 7 rows (empty)
        ensureAtLeastNRows(7);
        // 2) Fetch existing marks and prefill
        fetchAndPrefillExistingMarks();
        // 3) Handle update click
        updateBtn.setOnClickListener(view -> handleUpdate());
        return v;
    }

    /* -------------------- UI row helpers (same behavior as Submit) -------------------- */

    private void ensureAtLeastNRows(int n) {
        while (countRowsWithControls() < n) {
            addRow();
        }
        updatePlusMinusVisibility();
    }

    private void addRow() {

        View rowView = LayoutInflater.from(requireContext()).inflate(R.layout.subject_mark_row, rowContainer, false);

        // Adapter + fonts
        Spinner spinner = rowView.findViewById(R.id.spinner_subject);
        EditText mark   = rowView.findViewById(R.id.edit_mark);
        TextView sLbl   = rowView.findViewById(R.id.subject_label);
        TextView mLbl   = rowView.findViewById(R.id.mark_label);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(), R.array.subject_list, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        if (poppinsRegular != null) {
            if (sLbl != null) sLbl.setTypeface(poppinsRegular);
            if (mLbl != null) mLbl.setTypeface(poppinsRegular);
            if (mark != null) mark.setTypeface(poppinsRegular);
        }

        ImageButton plus  = rowView.findViewById(R.id.button_add);
        ImageButton minus = rowView.findViewById(R.id.button_remove);

        if (plus != null)  plus.setOnClickListener(v -> { addRow(); updatePlusMinusVisibility(); });

        if (minus != null) minus.setOnClickListener(v -> {
            rowContainer.removeView(rowView);
            // Always keep at least 1 row
            if (countRowsWithControls() == 0) addRow();
            updatePlusMinusVisibility();
        });

        // Insert row ABOVE the Update button (keep button at bottom)
        int idx = rowContainer.indexOfChild(updateBtn);
        if (idx == -1) rowContainer.addView(rowView);
        else rowContainer.addView(rowView, idx);
        updatePlusMinusVisibility();

    }



    private void updatePlusMinusVisibility() {

        List<View> rows = getRowsWithControls();
        int count = rows.size();

        for (int i = 0; i < count; i++) {
            View row = rows.get(i);
            ImageButton plus  = row.findViewById(R.id.button_add);
            ImageButton minus = row.findViewById(R.id.button_remove);

            boolean isLast = (i == count - 1);
            if (plus  != null) plus.setVisibility(isLast ? View.VISIBLE : View.GONE);

            if (minus != null) {
                // Only show "-" if you have at least 7 rows (same rule you used on Submit)
                minus.setVisibility(isLast && count >= 7 ? View.VISIBLE : View.GONE);
            }

        }

    }



    private List<View> getRowsWithControls() {

        List<View> list = new ArrayList<>();

        for (int i = 0; i < rowContainer.getChildCount(); i++) {

            View child = rowContainer.getChildAt(i);
            if (child.findViewById(R.id.button_add) != null && child.findViewById(R.id.button_remove) != null) {list.add(child);}
        }
        return list;
    }

    private int countRowsWithControls() {
        return getRowsWithControls().size();
    }

    /* -------------------- Prefill existing marks -------------------- */

    private void fetchAndPrefillExistingMarks() {
        // Expecting an endpoint like: POST get_marks.php {username}
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.getMarks(new UserOnlyRequest(currUsername)).enqueue(new retrofit2.Callback<GetMarksResponse>() {
            @Override
            public void onResponse(Call<GetMarksResponse> call, Response<GetMarksResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    List<AcademicRecordEntry> marks = response.body().marks;
                    if (marks == null) marks = new ArrayList<>();
                    // Make sure we have enough rows for all existing marks
                    ensureAtLeastNRows(Math.max(7, marks.size()));
                    // Fill rows
                    List<View> rows = getRowsWithControls();
                    for (int i = 0; i < marks.size() && i < rows.size(); i++) {
                        View row = rows.get(i);
                        Spinner spinner = row.findViewById(R.id.spinner_subject);
                        EditText edit   = row.findViewById(R.id.edit_mark);
                        AcademicRecordEntry e = marks.get(i);
                        if (spinner != null) spinner.setSelection(spinnerIndexFor(spinner, e.getSubject()));
                        if (edit != null)    edit.setText(String.valueOf(e.getMark()));
                    }
                    updatePlusMinusVisibility();
                } else {
                    Toast.makeText(getContext(), "Could not load existing marks.", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<GetMarksResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error loading marks: " + t.getMessage(), Toast.LENGTH_SHORT).show();

            }

        });

    }

    private int spinnerIndexFor(Spinner spinner, String value) {
        if (spinner == null || value == null) return 0;
        for (int i = 0; i < spinner.getCount(); i++) {
            Object item = spinner.getItemAtPosition(i);
            if (item != null && value.equalsIgnoreCase(item.toString())) return i;
        }
        return 0;
    }

    /* -------------------- Update (save) -------------------- */
    private void handleUpdate() {

        // Collect entries from all rows
        List<AcademicRecordEntry> entries = new ArrayList<>();
        String firstItem = getResources().getStringArray(R.array.subject_list)[0];
        boolean valid = true;

        for (View row : getRowsWithControls()) {
            Spinner spinner = row.findViewById(R.id.spinner_subject);
            EditText edit   = row.findViewById(R.id.edit_mark);
            if (spinner == null || edit == null) continue;
            String subject = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "";
            String markStr = edit.getText() != null ? edit.getText().toString().trim() : "";
            if (subject.isEmpty() || subject.equals(firstItem) || markStr.isEmpty()) {
                continue; // skip blank rows
            }

            try {
                int mark = Integer.parseInt(markStr);
                if (mark < 0 || mark > 100) {
                    edit.setError("Enter a value between 0 and 100");
                    valid = false;
                } else {
                    entries.add(new AcademicRecordEntry(subject, mark));
                }

            } catch (NumberFormatException nfe) {
                edit.setError("Invalid number");
                valid = false;
            }
        }

        if (!valid || entries.isEmpty()) {
            Toast.makeText(getContext(), "Please fix errors or enter at least one valid mark.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send to the same submit endpoint you already wired (server will overwrite existing rows)
        SubmitMarksRequest body = new SubmitMarksRequest(currUsername, entries);
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.submitMarks(body).enqueue(new retrofit2.Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {

                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    Integer aps = response.body().totalAPS;
                    Toast.makeText(getContext(), "Marks updated!" + (aps != null ? " APS: " + aps : ""), Toast.LENGTH_LONG).show();

                    // Show confirmation popup for updated marks
                    try {
                        android.app.Dialog dialog = new android.app.Dialog(requireContext());
                        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
                        dialog.setContentView(R.layout.conf_popup_marks_updated);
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
                        android.widget.ImageButton exitBtn = dialog.findViewById(R.id.btn_exit);

                        if (exitBtn != null) {
                            exitBtn.setOnClickListener(v2 -> dialog.dismiss());
                        }
                        dialog.show();

                    } catch (Exception ignored) {}
                } else {
                    String msg = (response.body() != null ? response.body().message : "Server error");
                    Toast.makeText(getContext(), "Update failed: " + msg, Toast.LENGTH_LONG).show();
                }

            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }

        });

    }

}