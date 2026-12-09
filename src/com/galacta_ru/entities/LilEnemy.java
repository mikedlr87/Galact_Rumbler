package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class LilEnemy extends GameObject {
    private int hp = 1;
    private final int points = 100;
    private final double baseX;
    private final double baseY;
    private final double phase;
    private final int level;
    private double elapsed = 0.0;

    public LilEnemy(double x, double y, int width, int height, double phase, int level) {
        super(x, y, width, height);
        this.baseX = x;
        this.baseY = y;
        this.phase = phase;
        this.level = level;
        loadSprite("/sprites/enemy_lil.png");
    }

    public void update(double dt, int screenWidth) {
        elapsed += dt;
        double freq = 2.0 + level * 0.45;
        double ampX = 28.0 + level * 8.0;
        double ampY = 14.0 + level * 4.0;

        double offsetX = Math.sin(elapsed * freq + phase) * ampX;
        double waveY = Math.cos(elapsed * (freq * 0.65) + phase) * ampY;

        x = Math.max(15, Math.min(screenWidth - width - 15, baseX + offsetX));
        y = Math.max(45, baseY + waveY);
    }

    public void takeDamage(int dmg) {
        hp -= dmg;
        if (hp <= 0) {
            active = false;
        }
    }

    public int getPoints() {
        return points;
    }

    @Override
    public void render(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2.setColor(Color.GREEN);
            g2.fillRoundRect((int) x, (int) y, width, height, 8, 8);
        }
    }
}