package com.galacta_ru.game;

public class ScoreManager {
    public static final int MAX_LIVES = 5;

    private int score = 0;
    private int highScore = 0;
    private int lives = 3;

    public void reset() {
        score = 0;
        lives = 3;
    }

    public void addPoints(int pts) {
        score += pts;
        if (score > highScore) {
            highScore = score;
        }
    }

    public void addLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    public void loseLife() {
        lives = Math.max(0, lives - 1);
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getLives() {
        return lives;
    }
}