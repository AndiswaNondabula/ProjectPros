package com.example.careerpath;



import android.os.Bundle;

import android.widget.ListView;

import android.widget.Toast;



import androidx.appcompat.app.AppCompatActivity;



import com.example.careerpath.models.CourseItem;



import org.json.JSONArray;

import org.json.JSONObject;



import java.util.ArrayList;

import java.util.HashMap;

import java.util.List;

import java.util.Map;



import okhttp3.ResponseBody;

import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class ViewBookmarkedCourses extends AppCompatActivity {



    private ListView listView;

    private CoursesAdapter adapter;

    private final List<CourseItem> data = new ArrayList<>();



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Reuse the same layout as ViewAllCourses

        setContentView(R.layout.activity_view_bookmarked_courses);



        listView = findViewById(R.id.coursesList);



        final String username = LoginFragment.getCurrentUsername(this);

        if (username == null || username.trim().isEmpty()) {

            Toast.makeText(this, "No username in session", Toast.LENGTH_LONG).show();

            finish();

            return;

        }



        adapter = new CoursesAdapter(this, data, new CoursesAdapter.OnRowAction() {

            @Override

            public void onBookmarkToggled(int position, CourseItem item, boolean isBookmarked) {

                // In the bookmarked screen, toggling OFF should remove it immediately.

                if (!isBookmarked) {

                    apiHandler.deleteBookmarkedCourse(

                            ViewBookmarkedCourses.this,

                            username,

                            item.courseId,

                            new apiHandler.ApiCallback() {

                                @Override

                                public void onSuccess(String response) {

                                    // Remove from the list and update UI

                                    data.remove(position);

                                    adapter.notifyDataSetChanged();

                                    Toast.makeText(ViewBookmarkedCourses.this,

                                            "Bookmark removed", Toast.LENGTH_SHORT).show();

                                }



                                @Override

                                public void onError(String error) {

                                    // Revert on failure

                                    item.bookmarked = true;

                                    adapter.notifyDataSetChanged();

                                    Toast.makeText(ViewBookmarkedCourses.this,

                                            "Failed to remove bookmark: " + error,

                                            Toast.LENGTH_LONG).show();

                                }

                            }

                    );

                } else {

                    // If user taps again to "re-bookmark" here, just send bookmark (optional)

                    apiHandler.bookmarkCourse(

                            ViewBookmarkedCourses.this,

                            username,

                            item.courseId,

                            new apiHandler.ApiCallback() {

                                @Override public void onSuccess(String response) { /* no-op */ }

                                @Override public void onError(String error) {

                                    item.bookmarked = false;

                                    adapter.notifyDataSetChanged();

                                    Toast.makeText(ViewBookmarkedCourses.this,

                                            "Bookmark failed: " + error, Toast.LENGTH_LONG).show();

                                }

                            }

                    );

                }

            }



            @Override

            public void onViewUniversitiesClicked(int position, CourseItem item) {

                // Same as ViewAllCoursesActivity: open the single-course fragment

                BookmarkedCoursesFragment frag = BookmarkedCoursesFragment.newInstanceSingle(

                        username,

                        item.courseId,

                        item.courseName,

                        item.traitText

                );



                getSupportFragmentManager()

                        .beginTransaction()

                        .replace(android.R.id.content, frag)

                        .addToBackStack(null)

                        .commit();

            }

        });



        listView.setAdapter(adapter);



        loadBookmarkedCourses(username);

    }



    /** Loads only courses the user has bookmarked */

    private void loadBookmarkedCourses(String username) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);



        Map<String, String> body = new HashMap<>();

        body.put("username", username == null ? "" : username);



        api.getBookmarkedCourses(body).enqueue(new Callback<ResponseBody>() {

            @Override

            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> resp) {

                if (!resp.isSuccessful() || resp.body() == null) {

                    Toast.makeText(ViewBookmarkedCourses.this,

                            "Server error", Toast.LENGTH_LONG).show();

                    return;

                }

                try {

                    String json = resp.body().string();

                    JSONObject root = new JSONObject(json);



                    if (!"success".equalsIgnoreCase(root.optString("status"))) {

                        Toast.makeText(ViewBookmarkedCourses.this,

                                root.optString("message", "Failed"),

                                Toast.LENGTH_LONG).show();

                        return;

                    }



                    JSONArray arr = root.optJSONArray("courses");

                    data.clear();



                    if (arr != null) {

                        for (int i = 0; i < arr.length(); i++) {

                            JSONObject o = arr.getJSONObject(i);



                            // Accept either courseID or courseId

                            int id = o.has("courseID")

                                    ? o.optInt("courseID", 0)

                                    : o.optInt("courseId", 0);



                            String name   = o.optString("courseName");

                            String trait  = o.optString("traitText", "");



                            // In bookmarked list, everything starts as bookmarked = true

                            boolean bookmarked = true;



                            data.add(new CourseItem(id, name, trait, bookmarked));

                        }

                    }



                    adapter.notifyDataSetChanged();



                } catch (Exception e) {

                    Toast.makeText(ViewBookmarkedCourses.this,

                            "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                }

            }



            @Override

            public void onFailure(Call<ResponseBody> call, Throwable t) {

                Toast.makeText(ViewBookmarkedCourses.this,

                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }

}