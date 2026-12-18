// ViewAllCoursesActivity.java 

package com.example.careerpath;



import android.os.Bundle;

import android.util.Log;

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


public class ViewAllCoursesActivity extends AppCompatActivity {



    private static final String TAG = "ViewAllCourses";

    private ListView listView;

    private CoursesAdapter adapter;

    private final List<CourseItem> data = new ArrayList<>();



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_view_all_courses);



        listView = findViewById(R.id.coursesList);
        String username = LoginFragment.getCurrentUsername(this);


        adapter = new CoursesAdapter(this, data, new CoursesAdapter.OnRowAction() {




            @Override
            public void onBookmarkToggled(int position, CourseItem item, boolean isBookmarked) {



                final String u = LoginFragment.getCurrentUsername(ViewAllCoursesActivity.this);

                if (u == null || u.trim().isEmpty()) {

                    Toast.makeText(ViewAllCoursesActivity.this, "No username in session", Toast.LENGTH_LONG).show();

                    // Revert the toggle locally since we can't proceed

                    item.bookmarked = !isBookmarked;

                    adapter.notifyDataSetChanged();

                    return;

                }



                if (isBookmarked) {

                    // User just turned it ON -> create/update bookmark

                    apiHandler.bookmarkCourse(

                            ViewAllCoursesActivity.this,

                            u,

                            item.courseId,

                            new apiHandler.ApiCallback() {

                                @Override

                                public void onSuccess(String response) {

                                    // Success; do nothing (state is already ON)

                                    Toast.makeText(ViewAllCoursesActivity.this, "Bookmarked", Toast.LENGTH_SHORT).show();

                                }



                                @Override

                                public void onError(String error) {

                                    // Revert UI on failure

                                    item.bookmarked = false;

                                    adapter.notifyDataSetChanged();

                                    Toast.makeText(ViewAllCoursesActivity.this,

                                            "Bookmark failed: " + error, Toast.LENGTH_LONG).show();

                                }

                            }

                    );

                } else {

                    // User just turned it OFF -> delete bookmark

                    apiHandler.deleteBookmarkedCourse(

                            ViewAllCoursesActivity.this,

                            u,

                            item.courseId,

                            new apiHandler.ApiCallback() {

                                @Override

                                public void onSuccess(String response) {

                                    Toast.makeText(ViewAllCoursesActivity.this, "Bookmark removed", Toast.LENGTH_SHORT).show();

                                }



                                @Override

                                public void onError(String error) {

                                    // Revert UI on failure

                                    item.bookmarked = true;

                                    adapter.notifyDataSetChanged();

                                    Toast.makeText(ViewAllCoursesActivity.this,

                                            "Failed to remove bookmark: " + error, Toast.LENGTH_LONG).show();

                                }

                            }

                    );

                }

            }

            @Override

            public void onViewUniversitiesClicked(int position, CourseItem item) {

                // 1) Get username

                String username = LoginFragment.getCurrentUsername(ViewAllCoursesActivity.this);

                if (username == null || username.trim().isEmpty()) {

                    Toast.makeText(ViewAllCoursesActivity.this, "No username in session", Toast.LENGTH_LONG).show();

                    return;

                }



                // 2) Build fragment with SINGLE course args

                BookmarkedCoursesFragment frag = BookmarkedCoursesFragment.newInstanceSingle(
                        username,
                        item.courseId,
                        item.courseName,
                        item.traitText

                );



                // 3) Attach fragment. Use a container ID that exists in activity_view_all_courses.xml

                // If you don't have a dedicated container, you can use android.R.id.content.

                getSupportFragmentManager()

                        .beginTransaction()

                        .replace(android.R.id.content, frag) // or R.id.<your_root_container_id>

                        .addToBackStack(null)

                        .commit();

            }

        });

        listView.setAdapter(adapter);





        loadCourses(username);

    }



    /**

     * Calls the PHP endpoint that joins:

     *   - course (for courseName)

     *   - quiz_report (for reportText)

     * and returns JSON like:

     * {

     *   "status":"success",

     *   "courses":[

     *     {"courseName":"Computer Science","reportText":"You enjoy logic...","bookmarked":false},

     *     ...

     *   ]

     * }

     */

    private void loadCourses(String username) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);



        Map<String, String> body = new HashMap<>();

        body.put("username", username == null ? "" : username);



        api.getCoursesForUser(body).enqueue(new Callback<ResponseBody>() {

            @Override public void onResponse(Call<ResponseBody> call, Response<ResponseBody> resp) {

                if (!resp.isSuccessful() || resp.body() == null) {

                    Toast.makeText(ViewAllCoursesActivity.this, "Server error", Toast.LENGTH_LONG).show();

                    return;

                }

                try {

                    String json = resp.body().string();

                    JSONObject root = new JSONObject(json);

                    if (!"success".equals(root.optString("status"))) {

                        Toast.makeText(ViewAllCoursesActivity.this,

                                root.optString("message", "Failed"), Toast.LENGTH_LONG).show();

                        return;

                    }



                    JSONArray arr = root.optJSONArray("courses");

                    data.clear();

                    if (arr != null) {

                        for (int i = 0; i < arr.length(); i++) {

                            JSONObject o = arr.getJSONObject(i);
                            int id = o.has("courseID")? o.optInt("courseID") : o.optInt("courseID",0);

                            Log.d(TAG, "Parsed course -> id =" + id);
                            String name  = o.optString("courseName");

                            String trait = o.optString("traitText", "");

                            boolean bookmarked = o.optInt("bookmarked",0)==1; // keep existing field, set later if you track it

                            data.add(new CourseItem(id,name, trait, bookmarked));

                        }

                    }

                    adapter.notifyDataSetChanged();

                } catch (Exception e) {

                    Toast.makeText(ViewAllCoursesActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                }

            }



            @Override public void onFailure(Call<ResponseBody> call, Throwable t) {

                Toast.makeText(ViewAllCoursesActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();

            }

        });

    }

}