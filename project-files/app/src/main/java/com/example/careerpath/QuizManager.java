package com.example.careerpath;

import org.json.JSONArray;

public class QuizManager {
    private static QuizManager instance;
    private JSONArray questions;

    private QuizManager() {}

    public static synchronized QuizManager getInstance() {
        if(instance == null) {
            instance = new QuizManager();
        }
        return instance;
    }

    public JSONArray getQuestions() {
        return questions;
    }

    public void setQuestions(JSONArray questions) {
        this.questions = questions;
    }

    public void clearQuestions() {
        this.questions = null;
    }
}
