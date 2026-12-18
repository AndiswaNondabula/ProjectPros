package com.example.careerpath.models;



import java.util.List;



public class SubmitMarksRequest {

    private String username;
    private List<MarkSubmission> marks;
    public SubmitMarksRequest(String username, List<MarkSubmission> marks) {
        this.username = username;
        this.marks = marks;
    }

    public String getUsername() { return username; }
    public List<MarkSubmission> getMarks() { return marks; }

}