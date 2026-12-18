package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class UniRequirementPayload {

        @SerializedName("universityId") public int universityId;
        @SerializedName("courseId")     public int courseId;      // <-- lowercase d
        @SerializedName("requiredAps")  public int requiredAps;
        @SerializedName("subject")      public String subject;
        @SerializedName("hasSubjectMin")public boolean hasSubjectMin;
        @SerializedName("subjectMin")   public Integer subjectMin; // null -> SQL NULL


}
