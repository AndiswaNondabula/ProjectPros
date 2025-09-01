package com.example.careerpath;

public class UniRequirementPayload {
    public int universityId;

    public String subject;
    public int APS;
    public boolean hasSubjectMin;
    public int subjectMin;

    public UniRequirementPayload(int universityId,  String subject, int APS, boolean hasSubjectMin, int subjectMin) {
        this.universityId = universityId;
        this.subject = subject;
        this.APS = APS;
        this.hasSubjectMin = hasSubjectMin;
        this.subjectMin = subjectMin;
    }

}
