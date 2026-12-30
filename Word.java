package com.example.vocabquiz;

public class Word {
    private String english;
    private String chinese;

    public Word(String english, String chinese) {
        this.english = english.trim();
        this.chinese = chinese.trim();
    }

    public String getEnglish() {
        return english;
    }

    public String getChinese() {
        return chinese;
    }

    public boolean isCorrect(String userInput) {
        if (userInput == null) {
            return false;
        }
        return english.equalsIgnoreCase(userInput.trim());
    }

    public String getHint() {
        if (english.length() <= 1) {
            return english;
        }
        return english.charAt(0) + "_".repeat(english.length() - 1);
    }

    @Override
    public String toString() {
        return english + "（" + chinese + "）";
    }
}
