// CoursesAdapter.java 

package com.example.careerpath;



import android.content.Context;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.BaseAdapter;

import android.widget.ImageButton;

import android.widget.TextView;

import android.widget.Toast;



import androidx.annotation.NonNull;

import androidx.appcompat.widget.AppCompatButton;



import com.example.careerpath.models.CourseItem;



import java.util.List;



public class CoursesAdapter extends BaseAdapter {



    // Optional callbacks for row actions

    public interface OnRowAction {

        void onBookmarkToggled(int position, @NonNull CourseItem item, boolean isBookmarked);

        void onViewUniversitiesClicked(int position, @NonNull CourseItem item);

    }



    private final Context context;

    private final List<CourseItem> items;

    private final LayoutInflater inflater;

    private final OnRowAction callbacks;



    /** Use this if you don't need callbacks. */

    public CoursesAdapter(@NonNull Context context, @NonNull List<CourseItem> items) {

        this(context, items, null);

    }



    /** Use this if you want to handle bookmark/universities clicks in the Activity/Fragment. */

    public CoursesAdapter(@NonNull Context context, @NonNull List<CourseItem> items, OnRowAction callbacks) {

        this.context = context;

        this.items = items;

        this.inflater = LayoutInflater.from(context);

        this.callbacks = callbacks;

    }



    @Override public int getCount() { return items.size(); }

    @Override public CourseItem getItem(int position) { return items.get(position); }

    @Override public long getItemId(int position) { return position; }



    @Override

    public View getView(int position, View convertView, ViewGroup parent) {

        VH h;



        if (convertView == null) {

            // Make sure this filename matches your card XML in ViewAllCourses

            convertView = inflater.inflate(R.layout.course_card_for_view_all_courses, parent, false);

            h = new VH(convertView);

            convertView.setTag(h);

        } else {

            h = (VH) convertView.getTag();

        }



        final CourseItem item = getItem(position);



        // Bind text

        h.courseName.setText(item.courseName != null ? item.courseName : "");

        h.traitText.setText(item.traitText != null ? item.traitText : "");



        // Bookmark icon state

        h.bookmark.setImageResource(

                item.bookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_border

        );



        // ---- BOOKMARK: optimistic toggle + persist via apiHandler ----

        h.bookmark.setOnClickListener(v -> {

            String username = LoginFragment.getCurrentUsername(context);

            if (username == null || username.trim().isEmpty()) {

                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();

                return;

            }



            final boolean newState = !item.bookmarked;



            // Optimistic UI

            item.bookmarked = newState;

            h.bookmark.setImageResource(newState ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_border);



            if (callbacks != null) {

                callbacks.onBookmarkToggled(position, item, newState);

            }



            if (newState) {

                // Add bookmark

                apiHandler.bookmarkCourse(context, username, item.courseId, new apiHandler.ApiCallback() {

                    @Override

                    public void onSuccess(String response) {

                        // keep state

                        // (optional) Toast.makeText(context, "Bookmarked", Toast.LENGTH_SHORT).show();

                    }



                    @Override

                    public void onError(String error) {

                        // Revert on failure

                        item.bookmarked = false;

                        h.bookmark.setImageResource(R.drawable.ic_bookmark_border);

                        Toast.makeText(context, "Bookmark failed: " + error, Toast.LENGTH_SHORT).show();

                    }

                });

            } else {

                // Remove bookmark

                apiHandler.deleteBookmarkedCourse(context, username, item.courseId, new apiHandler.ApiCallback() {

                    @Override

                    public void onSuccess(String response) {

                        // keep state

                        // (optional) Toast.makeText(context, "Bookmark removed", Toast.LENGTH_SHORT).show();

                    }



                    @Override

                    public void onError(String error) {

                        // Revert on failure

                        item.bookmarked = true;

                        h.bookmark.setImageResource(R.drawable.ic_bookmark_filled);

                        Toast.makeText(context, "Unbookmark failed: " + error, Toast.LENGTH_SHORT).show();

                    }

                });

            }

        });

        // ---- END BOOKMARK ----



        // "View universities" button -> notify host

        h.viewUniversities.setOnClickListener(v -> {

            if (callbacks != null) {

                callbacks.onViewUniversitiesClicked(position, item);

            }

        });



        return convertView;

    }



    // ViewHolder

    private static class VH {

        final TextView courseName;

        final TextView traitText;

        final ImageButton bookmark;

        final AppCompatButton viewUniversities;



        VH(View root) {

            courseName = root.findViewById(R.id.course_view_all_courses);

            traitText = root.findViewById(R.id.trait_view_all_courses);

            bookmark = root.findViewById(R.id.bookmarkButton);

            viewUniversities = root.findViewById(R.id.view_universities_button);

        }

    }

}