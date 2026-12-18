package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class ApiResponse {
    public boolean ok;
    public String message;

    @SerializedName("totalAPS")
    public Integer totalAPS;

    // Change this from Integer to InsertedObject
    public InsertedObject inserted;

    // Optional: keep this for backward compatibility if needed elsewhere
    public Integer courseID;

    // Add this inner class to match the PHP response
    public static class InsertedObject {
        @SerializedName("courseID")
        public int courseId;
    }

    // Helper method to easily get the inserted course ID
    public int getInsertedCourseId() {
        if (inserted != null) {
            return inserted.courseId;
        }
        return -1; // or return courseID if you want backward compatibility
    }
}