package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class QuizQuestionPayload {

    @SerializedName("questionText")
     String questionText;
    @SerializedName("traitMeasured")
     String traitMeasured;

    public QuizQuestionPayload( String questionText, String traitMeasured) {
        this.questionText = questionText;
        this.traitMeasured = traitMeasured;

    }
}
