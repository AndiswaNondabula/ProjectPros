package com.example.careerpath.model;



import com.example.careerpath.UniRequirementItem;
import com.google.gson.annotations.SerializedName;

import java.util.List;



public class UpdateReqBody {

    @SerializedName("uniId")
    public int uniId;

    @SerializedName("courseId")
    public int courseId;

    @SerializedName("minRequiredAps")
    public int minRequiredAps;

    @SerializedName("Unirequirements")
    public List<UniRequirementItem> Unirequirements;

}