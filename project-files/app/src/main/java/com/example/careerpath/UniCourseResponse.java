package com.example.careerpath;



import com.google.gson.annotations.SerializedName;

import java.util.List;



public class UniCourseResponse {

    @SerializedName("status")
    public String status;
    @SerializedName("studentAPS")
    public Integer studentAPS;

    @SerializedName("data")
    public List<UniCourseItem> data;

    public String message;

}