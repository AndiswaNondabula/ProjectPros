package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class ApiResponse {
    public boolean ok;
    public String message;
    @SerializedName("totalAPS")
    public Integer totalAPS;
    public Integer inserted;
    public Integer courseID;


}
