package com.example.careerpath;



import com.google.gson.annotations.SerializedName;



public class Course {

    // Fields matching your DB JSON keys (from your screenshot)
    @SerializedName("courseID")
    public int courseID;

    @SerializedName("courseCode")
    public String courseCode;

    @SerializedName("courseName")
    public String courseName;

    // Optional fallback keys (in case other endpoints use these names)
    @SerializedName("id")
    public int id;

    @SerializedName("code")
    public String code;

    @SerializedName("name")
    public String name;



    // empty constructor (used when creating placeholder rows)
    public Course() {}


    // convenience constructor
    public Course(int id, String name, String code) {
        this.courseID = id;
        this.courseName = name;
        this.courseCode = code;
    }

    // Unified getters: prefer primary fields, fall back to legacy fields
    public int getId() {
        return courseID != 0 ? courseID : id;
    }



    public String getCode() {
        if (courseCode != null && !courseCode.isEmpty()) return courseCode;
        if (code != null && !code.isEmpty()) return code;
        // last fallbck: return courseName so spinner shows something
        return courseName != null ? courseName : (name != null ? name : "");

    }



    public String getName() {
        if (courseName != null && !courseName.isEmpty()) return courseName;
        if (name != null && !name.isEmpty()) return name;
        return getCode();

    }



    // spinner will show getCode()
    @Override
    public String toString() {
        return getCode();

    }

}