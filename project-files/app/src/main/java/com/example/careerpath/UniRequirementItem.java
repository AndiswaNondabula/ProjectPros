package com.example.careerpath;
import com.google.gson.annotations.SerializedName;



public class UniRequirementItem {

    @SerializedName("subject")
    public String subject;

    @SerializedName("hasSubjectMin")
    public Boolean hasSubjectMin; // nullable

    @SerializedName("requiredAps")
    public Integer minSubjectAps;   // nullable

    public UniRequirementItem() {}

    public UniRequirementItem(String subject, Boolean hasSubjectMin, Integer minSubjectAps) {

        this.subject = subject;
        this.hasSubjectMin = hasSubjectMin;
        this.minSubjectAps = minSubjectAps;

    }



    @Override
    public String toString() {

        return subject + " (" + (minSubjectAps == null ? "null" : minSubjectAps) + ")";

    }

}