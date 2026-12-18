package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class AcademicRecordEntry {

    @SerializedName("subject")
    private String subject;

    @SerializedName("mark")
    private int mark;


    public AcademicRecordEntry(String subject, int mark) {
        this.subject = subject;
        this.mark = mark;
    }

    public String getSubject() {
        return subject;
    }

    public int getMark() {
        return mark;

    }


}
