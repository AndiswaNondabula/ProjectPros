package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetUniReqResponse {
    @SerializedName("minRequiredAps")
    public int minRequiredAps;

    @SerializedName("Unirequirements")
    public List<UniRequirementItem> Unirequirements;
}
