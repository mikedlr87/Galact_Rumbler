package com.galacta_ru.ui;

import com.galacta_ru.game.ScoreManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class GameOverScreen {
    public void render(Graphics2D g2, ScoreManager scoreManager, int width, int height) {
        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRect(0, 0, width, height);

        g2.setColor(Color.RED);
        g2.setFont(new Font("Monospaced", Font.BOLD, 44));
        String over = "GAME OVER";
        int overW = g2.getFontMetrics().stringWidth(over);
        g2.drawString(over, (width - overW) / 2, height / 2 - 45);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        String scoreText = "PUNTUACION FINAL: " + scoreManager.getScore();
        int scoreW = g2.getFontMetrics().stringWidth(scoreText);
        g2.drawString(scoreText, (width - scoreW) / 2, height / 2 + 5);

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        String retry = "PRESIONA ENTER PARA REINICIAR";
        int retryW = g2.getFontMetrics().stringWidth(retry);
        g2.drawString(retry, (width - retryW) / 2, height / 2 + 55);
    }
}