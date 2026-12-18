package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class CourseSummary {

    @SerializedName("courseId")
    public int courseId;

    @SerializedName("courseName")
    public String courseName;

    @SerializedName("reportText")
    public String reportText;

}