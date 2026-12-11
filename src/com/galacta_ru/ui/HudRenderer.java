package com.galacta_ru.ui;

import com.galacta_ru.game.ScoreManager;
import com.galacta_ru.game.WaveManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class HudRenderer {
    public void render(Graphics2D g2, ScoreManager scoreManager, WaveManager waveManager, int width) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 15));

        g2.drawString("PUNTOS: " + scoreManager.getScore(), 14, 24);
        g2.drawString("RECORD: " + scoreManager.getHighScore(), 175, 24);
        g2.drawString(waveManager.getLevelTitle() + " (" + waveManager.getWaveInLevel() + "/2)", 340, 24);
        g2.drawString("VIDAS: " + scoreManager.getLives(), width - 110, 24);
    }
}