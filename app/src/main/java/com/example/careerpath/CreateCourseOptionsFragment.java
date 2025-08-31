package com.example.careerpath;



import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;

import androidx.fragment.app.Fragment;



import android.text.TextUtils;

import android.util.TypedValue;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.view.ViewParent;

import android.widget.ArrayAdapter;

import android.widget.EditText;

import android.widget.ImageButton;

import android.widget.LinearLayout;

import android.widget.ScrollView;

import android.widget.Spinner;

import android.widget.Toast;



import androidx.appcompat.widget.AppCompatButton;



import java.util.ArrayList;

import java.util.LinkedHashSet;

import java.util.List;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



/**

 * Create Course Options:

 * - Dynamic "University offering course" rows (spinner + + / −)

 * - Dynamic "Bursary link" rows (EditText + + / −)

 *

 * Uses your included rows as the first row and creates additional rows by inflating

 * the same XMLs programmatically.

 */

public class CreateCourseOptionsFragment extends Fragment {



    // ====== UI roots ======

    private ScrollView formScroll;
    private LinearLayout courseFormContainer;



    // ====== University Rows ======

    // We'll reparent the first included row into this programmatic container
    private LinearLayout uniRowsHolder;                   // vertical container for all uni rows
    private final List<UniRow> uniRows = new ArrayList<>();



    // ====== Bursary Rows ======

    private LinearLayout bursaryRowsHolder;               // vertical container for all bursary rows
    private final List<BursaryRow> bursaryRows = new ArrayList<>();


    // ====== Course fields ======
    private EditText etCourseCode;
    private EditText etDegreeType;
    private EditText etCourseName;
    private AppCompatButton btnSaveCourse;



    // ====== Universities data ======

    private final List<IdName> universities = new ArrayList<>();
    private ArrayAdapter<IdName> uniAdapter;



    private LayoutInflater inflater;
    public CreateCourseOptionsFragment() {}



    @Override

    public View onCreateView(@NonNull LayoutInflater inf, ViewGroup container, Bundle savedInstanceState) {
        this.inflater = inf;
        View v = inf.inflate(R.layout.fragment_create_course_options, container, false);

        // Base containers
        formScroll          = v.findViewById(R.id.form_scroll);
        courseFormContainer = v.findViewById(R.id.course_form_container);

        // ====== 1) UNIVERSITY SECTION ======
        // Find the first included row in your layout

        View firstUniRow = v.findViewById(R.id.university_offering_course_row);

        if (firstUniRow == null) {
            Toast.makeText(getContext(), "Missing university_offering_course_row in layout", Toast.LENGTH_LONG).show();
            return v;
        }

        // Create a vertical holder for all uni rows
        uniRowsHolder = new LinearLayout(requireContext());
        uniRowsHolder.setOrientation(LinearLayout.VERTICAL);
        uniRowsHolder.setClipChildren(false);
        uniRowsHolder.setClipToPadding(false);

        uniRowsHolder.addView(firstUniRow);
        firstUniRow.setElevation(dp(8));
        UniRow base = wireUniRow(firstUniRow);

        // Insert holder directly below the first included row, then move the row inside it
        ViewGroup uniParent = (ViewGroup) firstUniRow.getParent();
        int uniIndex = uniParent.indexOfChild(firstUniRow);
        uniParent.addView(uniRowsHolder, uniIndex + 1);
        uniParent.removeView(firstUniRow);
        uniRowsHolder.addView(firstUniRow);

        // Wire the first row
        UniRow first = wireUniRow(firstUniRow);
        uniRows.add(first);

        // Prepare uni adapter (we'll fill it after fetching)
        uniAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, universities);
        uniAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Fetch universities and attach to spinners
        fetchUniversities();

        // ====== 2) BURSARY SECTION ======
        View firstBursaryRow = v.findViewById(R.id.bursary_links_container);
        if (firstBursaryRow == null) {
            Toast.makeText(getContext(), "Missing bursary_links_container in layout", Toast.LENGTH_LONG).show();
            return v;

        }

        bursaryRowsHolder = new LinearLayout(requireContext());
        bursaryRowsHolder.setOrientation(LinearLayout.VERTICAL);
        bursaryRowsHolder.setClipChildren(false);
        bursaryRowsHolder.setClipToPadding(false);

        ViewGroup bursaryParent = (ViewGroup) firstBursaryRow.getParent();
        int bursaryIndex = bursaryParent.indexOfChild(firstBursaryRow);
        bursaryParent.addView(bursaryRowsHolder, bursaryIndex + 1);
        bursaryParent.removeView(firstBursaryRow);
        bursaryRowsHolder.addView(firstBursaryRow);

        BursaryRow bFirst = wireBursaryRow(firstBursaryRow);
        bursaryRows.add(bFirst);

        // ====== Course fields & Save ======
        etCourseCode  = v.findViewById(R.id.et_course_code);
        etDegreeType  = v.findViewById(R.id.et_degree_type);
        etCourseName  = v.findViewById(R.id.et_course_name);
        btnSaveCourse = v.findViewById(R.id.btn_save_course);
        btnSaveCourse.setOnClickListener(view -> onSaveCourse());

        // Initial visibility states
        updateUniPlusMinusVisibility();
        updateBursaryPlusMinus();
        return v;
    }



    /* ====================== University Section ======================= */

    private static class UniRow {
        View root;
        Spinner spinner;
        ImageButton add;
        ImageButton remove;

    }



    /** Wires an existing row view (either included or inflated) and returns holder */

    private UniRow wireUniRow(View row) {
        UniRow holder = new UniRow();
        holder.root    = row;
        holder.spinner = row.findViewById(R.id.spinner_university);
        holder.add     = row.findViewById(R.id.button_add);
        holder.remove  = row.findViewById(R.id.butn_remove);

        // Make sure buttons respond to touches within a ScrollView
        ensureButtonClickable(holder.add);
        ensureButtonClickable(holder.remove);

        holder.add.setOnClickListener(v ->{
            Toast.makeText(getContext(), "Add clicked", Toast.LENGTH_SHORT).show();
            addUniRow();
            updateUniPlusMinusVisibility();
            scrollToBottom();
        });

        // Bind click listeners
        if (holder.add != null) {

            holder.add.setOnClickListener(v -> {
                addUniRow();
                updateUniPlusMinusVisibility();
                scrollToBottom();
            });

        }

        if (holder.remove != null) {
            holder.remove.setOnClickListener(v -> {
                if (uniRows.size() > 1) {
                    uniRowsHolder.removeView(holder.root);
                    uniRows.remove(holder);
                    updateUniPlusMinusVisibility();

                } else {
                    Toast.makeText(getContext(), "At least one university row is required", Toast.LENGTH_SHORT).show();
                }
            });
        }
        return holder;

    }



    /** Inflates and appends a new university row, using your reusable row XML */

    private void addUniRow() {

        View row = inflater.inflate(R.layout.university_offering_course_row, uniRowsHolder, false);
        UniRow holder = wireUniRow(row);

        // Attach the adapter (if we already fetched data)
        if (uniAdapter != null) {
            holder.spinner.setAdapter(uniAdapter);
        }
        uniRowsHolder.addView(row);
        uniRows.add(holder);
    }

    private int dp(int dp){
        float density = getResources().getDisplayMetrics().density;
        return (int)(dp*density);
    }


    /** Last row shows '+', all rows show '−' (except when only 1) */

    private void updateUniPlusMinusVisibility() {
        int count = uniRows.size();
        for (int i = 0; i < count; i++) {
            UniRow r = uniRows.get(i);
            if (r.add != null)    r.add.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            if (r.remove != null) r.remove.setVisibility(count > 1 ? View.VISIBLE : View.GONE);
        }

    }



    /** Loads universities and attaches to all existing spinners */

    private void fetchUniversities() {
        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        api.listUniversities().enqueue(new Callback<List<IdName>>() {
            @Override public void onResponse(Call<List<IdName>> call, Response<List<IdName>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    universities.clear();
                    universities.add(new IdName(0, "Select University"));
                    universities.addAll(response.body());
                    uniAdapter.notifyDataSetChanged();

                    // Attach adapter to all currently existing uni spinners
                    for (UniRow r : uniRows) {
                        r.spinner.setAdapter(uniAdapter);
                    }

                } else {
                    Toast.makeText(getContext(), "Failed to load universities", Toast.LENGTH_SHORT).show();
                }

            }

            @Override public void onFailure(Call<List<IdName>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }



    /* ====================== Bursary Section ======================= */



    private static class BursaryRow {
        View root;
        EditText linkEt;
        ImageButton add;
        ImageButton remove;

    }

    /** Wires an existing bursary row (included or inflated) */
    private BursaryRow wireBursaryRow(View row) {
        BursaryRow holder = new BursaryRow();
        holder.root   = row;
        holder.linkEt = row.findViewById(R.id.et_bursary_link);
        holder.add    = row.findViewById(R.id.button_add_link);
        holder.remove = row.findViewById(R.id.button_remove_link);

        ensureButtonClickable(holder.add);
        ensureButtonClickable(holder.remove);

        if (holder.add != null) {
            holder.add.setOnClickListener(v -> {
                addBursaryRow();
                updateBursaryPlusMinus();
                scrollToBottom();
            });
        }

        if (holder.remove != null) {
            holder.remove.setOnClickListener(v -> {
                if (bursaryRows.size() > 1) {
                    bursaryRowsHolder.removeView(holder.root);
                    bursaryRows.remove(holder);
                    updateBursaryPlusMinus();
                } else {
                    Toast.makeText(getContext(), "At least one bursary link is required", Toast.LENGTH_SHORT).show();
                }
            });
        }
        return holder;
    }



    /** Inflates and appends a new bursary row using your reusable layout */

    private void addBursaryRow() {
        View row = inflater.inflate(R.layout.bursary_link_container_row, bursaryRowsHolder, false);
        BursaryRow holder = wireBursaryRow(row);
        bursaryRowsHolder.addView(row);
        bursaryRows.add(holder);
    }



    private void updateBursaryPlusMinus() {
        int count = bursaryRows.size();
        for (int i = 0; i < count; i++) {
            BursaryRow r = bursaryRows.get(i);
            if (r.add != null)    r.add.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            if (r.remove != null) r.remove.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

        }

    }



    private List<String> collectBursaryLinks() {
        List<String> links = new ArrayList<>();
        for (BursaryRow r: bursaryRows) {
            String url = r.linkEt.getText() == null ? "" : r.linkEt.getText().toString().trim();
            if (!TextUtils.isEmpty(url)) links.add(url);
        }
        return links;

    }



    /* ====================== Save & Helpers ======================= */



    private void onSaveCourse() {
        // Bind fields
        if (etCourseCode == null || etDegreeType == null || etCourseName == null) {
            Toast.makeText(getContext(), "Missing course fields", Toast.LENGTH_LONG).show();
            return;
        }

        String courseCode = safe(etCourseCode);
        String degreeType = safe(etDegreeType);
        String courseName = safe(etCourseName);

        if (TextUtils.isEmpty(courseCode)) { etCourseCode.setError("Required"); return; }
        if (TextUtils.isEmpty(degreeType)) { etDegreeType.setError("Required"); return; }
        if (TextUtils.isEmpty(courseName)) { etCourseName.setError("Required"); return; }

        // Collect unique selected university IDs
        LinkedHashSet<Integer> uniIdsSet = new LinkedHashSet<>();

        for (UniRow r : uniRows) {
            Object item = r.spinner.getSelectedItem();
            if (item instanceof IdName) {
                IdName sel = (IdName) item;
                if (sel.id > 0) uniIdsSet.add(sel.id);
            }
        }

        if (uniIdsSet.isEmpty()) {
            Toast.makeText(getContext(), "Please add at least one university", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Integer> uniIds = new ArrayList<>(uniIdsSet);

        // Collect bursary links
        List<String> bursaryLinks = collectBursaryLinks();



        // TODO: POST to your API here:
        // CreateCourseRequest body = new CreateCourseRequest();
        // body.courseCode = courseCode;
        // body.degreeType = degreeType;
        // body.courseName = courseName;
        // body.uniIds = uniIds;
        // body.bursaryLinks = bursaryLinks;
        //

        // btnSaveCourse.setEnabled(false);
        // CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        // api.createCourse(body).enqueue(new Callback<ApiResponse>() {
        //   @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> resp) {
        //       btnSaveCourse.setEnabled(true);
        //       if (!isAdded()) return;
        //       if (resp.isSuccessful() && resp.body()!=null && resp.body().ok) {
        //           Toast.makeText(getContext(),"Course saved!",Toast.LENGTH_LONG).show();
        //           clearForm();
        //       } else {
        //           String msg = resp.body()!=null ? resp.body().message : "Server error";
        //           Toast.makeText(getContext(),"Save failed: "+msg,Toast.LENGTH_LONG).show();
        //       }
        //   }

        //   @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
        //       btnSaveCourse.setEnabled(true);
        //       if (!isAdded()) return;
        //       Toast.makeText(getContext(),"Network error: "+t.getMessage(),Toast.LENGTH_LONG).show();
        //   }
        // });

        // For now, show a preview of what would be sent:
        Toast.makeText(getContext(), "Course:\n" + courseCode + " | " + degreeType + " | " + courseName + "\nUnis: " + uniIds + "\nBursaries: " + bursaryLinks.size(), Toast.LENGTH_LONG).show();

    }



    private void clearForm() {
        etCourseCode.setText("");
        etDegreeType.setText("");
        etCourseName.setText("");

        // Reset uni rows to single fresh row
        uniRowsHolder.removeAllViews();
        uniRows.clear();
        View firstUni = inflater.inflate(R.layout.university_offering_course_row, uniRowsHolder, false);
        UniRow firstHolder = wireUniRow(firstUni);
        uniRowsHolder.addView(firstUni);
        uniRows.add(firstHolder);
        if (uniAdapter != null) firstHolder.spinner.setAdapter(uniAdapter);
        updateUniPlusMinusVisibility();

        // Reset bursary rows to single fresh row
        bursaryRowsHolder.removeAllViews();
        bursaryRows.clear();
        View firstB = inflater.inflate(R.layout.bursary_link_container_row, bursaryRowsHolder, false);
        BursaryRow bHolder = wireBursaryRow(firstB);
        bursaryRowsHolder.addView(firstB);
        bursaryRows.add(bHolder);
        updateBursaryPlusMinus();

        // Scroll to top
        if (formScroll != null) {
            formScroll.post(() -> formScroll.smoothScrollTo(0, 0));

        }

    }



    @SuppressLint("ClickableViewAccessibility")
    private void ensureButtonClickable(ImageButton btn) {

        if (btn == null) return;
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setFocusableInTouchMode(false);
        btn.setSoundEffectsEnabled(true);

        btn.setOnTouchListener((v, event) -> {
            // Prevent ScrollView from stealing the touch
            ViewParent p = v.getParent();
            while (p instanceof ViewGroup) {
                ((ViewGroup) p).requestDisallowInterceptTouchEvent(true);
                p = p.getParent();
            }
            return false;
        });

    }

    private void scrollToBottom() {
        if (formScroll != null) {
            formScroll.post(() -> formScroll.fullScroll(View.FOCUS_DOWN));
        }

    }

    private String safe(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

}