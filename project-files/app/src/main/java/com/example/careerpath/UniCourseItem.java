package com.example.careerpath;



import com.google.gson.annotations.SerializedName;

import java.util.List;



public class UniCourseItem {



    @SerializedName("uniID")

    public int uniID;



    @SerializedName("uniName")

    public String uniName;



    // e.g., "Rondebosch · Cape Town · Western Cape"

    @SerializedName("address")

    public String address;



    @SerializedName("website")

    public String website;



    // Overall minimum APS to enter the course at this uni (nullable)

    @SerializedName("minAPS")

    public Integer minAPS;



    // <-- Uses YOUR model for per-subject requirements

    @SerializedName("requiredSubjects")

    public List<UniRequirementItem> requiredSubjects;



    // List of bursary URLs (can be empty)

    @SerializedName("bursaries")

    public List<String> bursaries;



    // Computed on backend (recommended)

    @SerializedName("meetsAps")

    public boolean meetsAps;



    @SerializedName("meetsSubjects")

    public boolean meetsSubjects;



    @SerializedName("qualifies")

    public boolean qualifies;

}