

package com.example.careerpath;
import com.google.gson.annotations.SerializedName;



public class ChosenCareer {

    @SerializedName("careerID") public int careerId;
    @SerializedName("name")     public String name;         // careerOptTitle in DB
    @SerializedName("description") public String description; // careerOptDescr in DB
    @SerializedName("bookmarkDate") public String bookmarkDate; // optional

} 