package com.example.careerpath.models;



public class MarkSubmission {

    private String username;

    private String subject;

    private int mark;



    public MarkSubmission(String username, String subject, int mark) {

        this.username = username;

        this.subject = subject;

        this.mark = mark;

    }



    // Getters

    public String getUsername() {

        return username;

    }



    public String getSubject() {

        return subject;

    }



    public int getMark() {

        return mark;

    }



    // Setters

    public void setUsername(String username) {

        this.username = username;

    }



    public void setSubject(String subject) {

        this.subject = subject;

    }



    public void setMark(int mark) {

        this.mark = mark;

    }

}