package com.example.bloodbucket.models;

import java.io.Serializable;

public class ReviewModel implements Serializable {
    String question, answer;

    public ReviewModel(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}
