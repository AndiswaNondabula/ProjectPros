package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ChosenCareersResponse {
    @SerializedName("status")
    public String status;

    @SerializedName("message")
    public String message;

    @SerializedName("careers")
    public List<ChosenCareer> careers;

    @SerializedName("data")
    public List<CourseSummary> data;



}
