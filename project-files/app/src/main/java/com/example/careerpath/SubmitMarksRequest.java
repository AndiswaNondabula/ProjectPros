package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SubmitMarksRequest {
    @SerializedName("username")
    private String username;

    @SerializedName("marks")
    private List<AcademicRecordEntry> records;

    public SubmitMarksRequest(String username,List<AcademicRecordEntry> records) {
        this.records = records;
        this.username = username;
    }
}
