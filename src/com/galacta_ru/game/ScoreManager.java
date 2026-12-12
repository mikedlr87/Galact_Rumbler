package com.galacta_ru.game;

import com.galacta_ru.core.ScoreBoardStorage;
import com.galacta_ru.core.ScoreBoardStorage.ScoreEntry;
import java.util.Collections;
import java.util.List;

public class ScoreManager {
    public static final int MAX_LIVES = 5;

    private final ScoreBoardStorage storage;
    private List<ScoreEntry> topScores;
    private int score = 0;
    private int highScore = 0;
    private int lives = 3;

    public ScoreManager() {
        this.storage = new ScoreBoardStorage();
        loadBoard();
    }

    public void reloadBoard() {
        loadBoard();
    }

    private void loadBoard() {
        this.topScores = storage.loadScores();
        this.highScore = topScores.isEmpty() ? 0 : topScores.get(0).getScore();
    }

    public void recordMatchScore(String playerTag, int levelReached) {
        if (score > 0) {
            this.topScores = storage.recordScore(playerTag, score, levelReached);
            if (!topScores.isEmpty() && topScores.get(0).getScore() > highScore) {
                highScore = topScores.get(0).getScore();
            }
        }
    }

    public List<ScoreEntry> getTopScores() {
        return topScores == null ? Collections.emptyList() : Collections.unmodifiableList(topScores);
    }

    public void reset() {
        loadBoard();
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