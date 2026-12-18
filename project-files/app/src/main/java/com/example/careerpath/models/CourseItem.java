package com.example.careerpath.models;

public class CourseItem {
    public final String courseName;
    public final String traitText;
    public boolean bookmarked;
    public final int courseId;

    public CourseItem(int courseId, String courseName, String traitText, boolean bookmarked){
        this.courseId = courseId;
        this.courseName = courseName;
        this.traitText = traitText;
        this.bookmarked = bookmarked;
    }


}
