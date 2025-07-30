package com.example.careerpath;

import java.io.Serializable;

public class SubjectMarkEntry implements Serializable {
    private String subject;
    private int mark;

    public SubjectMarkEntry(String subject, int mark) {
        this.subject = subject;
        this.mark = mark;
    }

    public String getSubject() {
        return subject;
    }

    public int getMark() {
        return mark;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }
    public void setMark(int mark) {
        this.mark  = mark;
    }


    @Override
    public String toString() {
        return "SubjectMarkEntry{" + "Subject" + subject + ", Mark=" + mark + '}';
    }
}
