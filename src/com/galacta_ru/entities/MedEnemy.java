package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class MedEnemy extends GameObject {
    private int hp;
    private final int points = 250;
    private final double baseX;
    private final double baseY;
    private final double phase;
    private final int level;
    private double elapsed = 0.0;

    public MedEnemy(double x, double y, int width, int height, double phase, int level) {
        super(x, y, width, height);
        this.baseX = x;
        this.baseY = y;
        this.phase = phase;
        this.level = level;
        this.hp = 1 + level;
        loadSprite("/sprites/enemy_med.png");
    }

    public void update(double dt, int screenWidth) {
        elapsed += dt;
        
        double lx = Math.sin(elapsed * (1.4 + level * 0.25) + phase) * 52.0;
        double ly = Math.sin(elapsed * (2.8 + level * 0.35) + phase * 0.5) * 18.0;

        x = Math.max(15, Math.min(screenWidth - width - 15, baseX + lx));
        y = Math.max(55, baseY + ly);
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
            g2.setColor(Color.ORANGE);
            g2.fillRect((int) x, (int) y, width, height);
            g2.setColor(Color.YELLOW);
            g2.fillRect((int) (x + 6), (int) (y + 6), width - 12, height - 12);
        }
    }
}