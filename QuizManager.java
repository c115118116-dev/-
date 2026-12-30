package com.example.vocabquiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizManager {
    private List<Word> allWords;
    private List<Word> quizWords;
    private List<Word> wrongWords;
    private int currentIndex;
    private int score;

    public QuizManager() {
        allWords = new ArrayList<>();
        allWords.add(new Word("apple", "蘋果"));
        allWords.add(new Word("banana", "香蕉"));
        allWords.add(new Word("library", "圖書館"));
        allWords.add(new Word("computer", "電腦"));
        allWords.add(new Word("mountain", "山脈"));
        allWords.add(new Word("umbrella", "雨傘"));
        allWords.add(new Word("hospital", "醫院"));
        allWords.add(new Word("bicycle", "腳踏車"));
        allWords.add(new Word("language", "語言"));
        allWords.add(new Word("chocolate", "巧克力"));
        allWords.add(new Word("journey", "旅程"));
        allWords.add(new Word("weather", "天氣"));

        quizWords = new ArrayList<>();
        wrongWords = new ArrayList<>();
    }

    public int getTotalAvailableWords() {
        return allWords.size();
    }

    public void startQuiz(int count) {
        if (count < 1 || count > allWords.size()) {
            throw new IllegalArgumentException("題數必須介於 1 到 " + allWords.size() + " 之間");
        }
        List<Word> shuffled = new ArrayList<>(allWords);
        Collections.shuffle(shuffled);
        quizWords = new ArrayList<>(shuffled.subList(0, count));
        wrongWords.clear();
        currentIndex = 0;
        score = 0;
    }

    public Word getCurrentWord() {
        if (currentIndex < quizWords.size()) {
            return quizWords.get(currentIndex);
        }
        return null;
    }

    public boolean checkCurrentAnswer(String userInput) {
        Word current = getCurrentWord();
        if (current == null) {
            return false;
        }
        boolean correct = current.isCorrect(userInput);
        if (correct) {
            score++;
        } else {
            wrongWords.add(current);
        }
        return correct;
    }

    public void nextQuestion() {
        currentIndex++;
    }

    public boolean isFinished() {
        return currentIndex >= quizWords.size();
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return quizWords.size();
    }

    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public List<Word> getWrongWords() {
        return new ArrayList<>(wrongWords);
    }
}
