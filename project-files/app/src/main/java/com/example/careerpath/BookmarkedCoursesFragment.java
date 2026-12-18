// BookmarkedCoursesFragment.java

package com.example.careerpath;



import android.graphics.Color;

import android.graphics.Typeface;

import android.os.Bundle;

import android.text.TextUtils;

import android.text.util.Linkify;

import android.util.TypedValue;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ImageView;

import android.widget.LinearLayout;

import android.widget.TextView;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;


import java.util.ArrayList;
import java.util.LinkedHashSet;

import java.util.List;

import java.util.Set;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;

import retrofit2.Retrofit;

import retrofit2.converter.gson.GsonConverterFactory;



public class BookmarkedCoursesFragment extends Fragment {



    // ----------- ARG KEYS -----------

    private static final String ARG_USERNAME    = "username";

    private static final String ARG_COURSE_ID   = "courseId";

    private static final String ARG_DEGREE_TYPE = "degreeType";

    private static final String ARG_COURSE_NAME = "courseName";
    private static final String ARG_SINGLE_USERNAME   = "single_username";

    private static final String ARG_SINGLE_COURSE_ID  = "single_course_id";

    private static final String ARG_SINGLE_COURSE_NAME= "single_course_name";

    private static final String ARG_SINGLE_REPORT     = "single_report";





    // ----------- STATE -----------

    private String username;

    private int courseId = -1;

    private String degreeType;

    private String courseName;



    // UI roots

    private LinearLayout listOfUnisOfferingCourse; // @id/list_of_unis_offering_course

    private LinearLayout bursariesContainer;       // @id/bursaries

    private TextView tvHeaderDegreeCourse;         // @id/degree_type_course



    // Network

    private CareerPathApi api;



    // Footer bursaries (dedup)

    private final Set<String> bursarySet = new LinkedHashSet<>();
    private ArrayList<Integer> argCourseIds   = new ArrayList<>();

    private ArrayList<String>  argCourseNames = new ArrayList<>();

    private ArrayList<String>  argReportTexts = new ArrayList<>();


    public static BookmarkedCoursesFragment newInstance(

            @NonNull String username,

            int courseId,

            @NonNull String degreeType,

            @NonNull String courseName

    ) {

        BookmarkedCoursesFragment f = new BookmarkedCoursesFragment();

        Bundle b = new Bundle();

        b.putString(ARG_USERNAME, username);

        b.putInt(ARG_COURSE_ID, courseId);

        b.putString(ARG_DEGREE_TYPE, degreeType);

        b.putString(ARG_COURSE_NAME, courseName);

        f.setArguments(b);

        return f;

    }



    @Override

    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);



        if (getArguments() != null) {

            username    = getArguments().getString(ARG_USERNAME);

            courseId    = getArguments().getInt(ARG_COURSE_ID, -1);

            degreeType  = getArguments().getString(ARG_DEGREE_TYPE);

            courseName  = getArguments().getString(ARG_COURSE_NAME);

        }

        if (getArguments() != null) {

            // existing array mode reads...

            // username = getArguments().getString(ARG_USERNAME); etc.



            // Single-mode (preferred from ViewAllCoursesActivity)

            String u  = getArguments().getString(ARG_SINGLE_USERNAME, null);

            int cid   = getArguments().getInt(ARG_SINGLE_COURSE_ID, -1);

            String cn = getArguments().getString(ARG_SINGLE_COURSE_NAME, null);

            String rt = getArguments().getString(ARG_SINGLE_REPORT, null);



            if (u != null && cid > 0) {

                // Override to single-course mode

                this.username = u;
                this.courseId=cid;
                this.courseName=cn;


                // Build the arrays the rest of the fragment expects

                this.argCourseIds   = new ArrayList<>();
                this.argCourseNames = new ArrayList<>();
                this.argReportTexts = new ArrayList<>();
                
                argCourseIds.add(cid);
                argCourseNames.add(cn == null ? "" : cn);
                argReportTexts.add(rt == null ? "" : rt);

            }

        }



        Retrofit retrofit = new Retrofit.Builder()

                .baseUrl("http://10.0.2.2/careerpath_api/")

                .addConverterFactory(GsonConverterFactory.create())

                .build();

        api = retrofit.create(CareerPathApi.class);

    }



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_bookmarked_courses, parent, false);



        listOfUnisOfferingCourse = root.findViewById(R.id.list_of_unis_offering_course);

        bursariesContainer       = root.findViewById(R.id.bursaries);

        tvHeaderDegreeCourse     = root.findViewById(R.id.degree_type_course);



        // header: degreeType + courseName

        tvHeaderDegreeCourse.setText(safe(degreeType) + " " + safe(courseName));



        listOfUnisOfferingCourse.removeAllViews();

        bursariesContainer.removeAllViews();

        bursarySet.clear();



        if (courseId <= 0 || TextUtils.isEmpty(username)) {

            toast("Missing courseId or username");

            return root;

        }



        loadUnisForCourse(courseId, username);

        return root;

    }



    private void loadUnisForCourse(int courseId, @NonNull String username) {

        api.getUnisForCourse(courseId, username).enqueue(new Callback<UniCourseResponse>() {

            @Override

            public void onResponse(@NonNull Call<UniCourseResponse> call, @NonNull Response<UniCourseResponse> response) {

                if (!isAdded()) return;



                if (!response.isSuccessful() || response.body() == null) {

                    addInlineInfo(listOfUnisOfferingCourse, "Server error: HTTP " + response.code());

                    return;

                }

                UniCourseResponse body = response.body();

                if (!"ok".equalsIgnoreCase(body.status)) {

                    addInlineInfo(listOfUnisOfferingCourse, safe(body.message));

                    return;

                }



                List<UniCourseItem> items = body.data;

                if (items == null || items.isEmpty()) {

                    addInlineInfo(listOfUnisOfferingCourse, "No universities found for this course.");

                    return;

                }



                LayoutInflater inf = LayoutInflater.from(requireContext());

                for (UniCourseItem item : items) {

                    View uniCard = inf.inflate(R.layout.university_card, listOfUnisOfferingCourse, false);



                    TextView tvUni      = uniCard.findViewById(R.id.university);

                    TextView tvAddress  = uniCard.findViewById(R.id.adress);

                    TextView tvReqAps   = uniCard.findViewById(R.id.required_aps);

                    TextView tvReqSubjs = uniCard.findViewById(R.id.required_subjects);

                    TextView tvWebsite  = uniCard.findViewById(R.id.uni_website);

                    ImageView ivQual    = uniCard.findViewById(R.id.quaification_status);



                    // Uni name & address

                    tvUni.setText(safe(item.uniName));

                    tvAddress.setText(safe(item.address));



                    // APS: only the number or N/A – your XML already has the "APS required:" label

                    tvReqAps.setText(item.minAPS == null ? "N/A" : String.valueOf(item.minAPS));



                    // Subjects required: "Mathematics (APS 6), Physical Sciences"

                    if (item.requiredSubjects != null && !item.requiredSubjects.isEmpty()) {

                        StringBuilder sb = new StringBuilder();

                        for (int i = 0; i < item.requiredSubjects.size(); i++) {

                            UniRequirementItem r = item.requiredSubjects.get(i);

                            sb.append(safe(r.subject));

                            if (Boolean.TRUE.equals(r.hasSubjectMin) && r.minSubjectAps != null) {

                                sb.append(" (APS ").append(r.minSubjectAps).append(")");

                            }

                            if (i < item.requiredSubjects.size() - 1) sb.append(", ");

                        }

                        tvReqSubjs.setText(sb.toString());

                    } else {

                        tvReqSubjs.setText("None");

                    }



                    // Website (auto-link)

                    tvWebsite.setText(safe(item.website));

                    Linkify.addLinks(tvWebsite, Linkify.WEB_URLS);



                    // Qualification image

                    ivQual.setImageResource(item.qualifies

                            ? R.drawable.you_qualify

                            : R.drawable.you_do_not_qualify);



                    listOfUnisOfferingCourse.addView(uniCard);



                    // Collect bursaries for footer

                    if (item.bursaries != null) bursarySet.addAll(item.bursaries);

                }



                renderBursariesFooter();

            }



            @Override

            public void onFailure(@NonNull Call<UniCourseResponse> call, @NonNull Throwable t) {

                if (!isAdded()) return;

                addInlineInfo(listOfUnisOfferingCourse, "Failed to load universities: " + t.getMessage());

            }

        });

    }



    private void renderBursariesFooter() {

        bursariesContainer.removeAllViews();

        if (bursarySet.isEmpty()) {

            TextView tv = new TextView(requireContext());

            tv.setText("No bursaries listed.");

            tv.setTextSize(18);

            bursariesContainer.addView(tv);

            return;

        }

        for (String url : bursarySet) {

            TextView tv = new TextView(requireContext());

            tv.setText(url);

            tv.setTextSize(20);

            tv.setTextColor(Color.BLACK);
            tv.setLinkTextColor(Color.BLACK);

            tv.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);

            tv.setPadding(0, dp(4), 0, dp(4));

            Linkify.addLinks(tv, Linkify.WEB_URLS);

            bursariesContainer.addView(tv);

        }

    }
    public static BookmarkedCoursesFragment newInstanceSingle(

            @NonNull String username,

            int courseId,

            @NonNull String courseName,

            @NonNull String reportText

    ) {

        BookmarkedCoursesFragment f = new BookmarkedCoursesFragment();

        Bundle b = new Bundle();

        b.putString(ARG_SINGLE_USERNAME, username);

        b.putInt(ARG_SINGLE_COURSE_ID, courseId);

        b.putString(ARG_SINGLE_COURSE_NAME, courseName);

        b.putString(ARG_SINGLE_REPORT, reportText);

        f.setArguments(b);

        return f;

    }



    private void addInlineInfo(@NonNull LinearLayout parent, @NonNull String msg) {

        TextView tv = new TextView(requireContext());

        tv.setText(msg);

        tv.setTextSize(16);

        parent.addView(tv);

    }



    private int dp(int v) {

        return (int) TypedValue.applyDimension(

                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()

        );

    }



    private void toast(String m) {

        Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show();

    }

    private String safe(String s) { return s == null ? "" : s; }

} 