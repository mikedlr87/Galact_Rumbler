package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class BossEnemy extends GameObject {
    private int hp;
    private final int maxHp;
    private final int points = 1000;
    private final double baseY;
    private final double phase;
    private double elapsed = 0.0;

    public BossEnemy(double x, double y, int width, int height, int hp, double phase) {
        super(x, y, width, height);
        this.hp = hp;
        this.maxHp = hp;
        this.baseY = y;
        this.phase = phase;
        loadSprite("/sprites/enemy_boss.png");
    }

    public void update(double dt, int screenWidth) {
        elapsed += dt;
        double centerX = screenWidth / 2.0 - width / 2.0;
        double swayRadius = Math.min(220.0, screenWidth * 0.28);

        x = centerX + Math.sin(elapsed * 1.15 + phase) * swayRadius;
        y = baseY + Math.cos(elapsed * 2.3 + phase) * 14.0;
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

    public double getElapsed() {
        return elapsed;
    }

    @Override
    public void render(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2.setColor(new Color(180, 35, 60));
            g2.fillRoundRect((int) x, (int) y, width, height, 12, 12);
        }

        int barWidth = width;
        int filled = (int) (barWidth * Math.max(0.0, (double) hp / maxHp));
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect((int) x, (int) y - 8, barWidth, 5);
        g2.setColor(Color.RED);
        g2.fillRect((int) x, (int) y - 8, filled, 5);
    }
}