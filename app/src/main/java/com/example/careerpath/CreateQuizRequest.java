package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CreateQuizRequest {
    @SerializedName("quizID")
    public int quizId;

    @SerializedName("questions")
    public List<QuizQuestionPayload> questions;

    public CreateQuizRequest(int quizId, List<QuizQuestionPayload> questions) {
        this.quizId = quizId;
        this.questions = questions;
    }
}
