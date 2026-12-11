package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class Projectile extends GameObject {
    private final double vy;
    private final double vx;
    private final boolean fromPlayer;

    public Projectile(double x, double y, int width, int height, double vy, double vx, boolean fromPlayer) {
        super(x, y, width, height);
        this.vy = vy;
        this.vx = vx;
        this.fromPlayer = fromPlayer;
        loadSprite(fromPlayer ? "/sprites/laser_player.png" : "/sprites/laser_enemy.png");
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    public boolean isFromPlayer() {
        return fromPlayer;
    }

    @Override
    public void render(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2.setColor(fromPlayer ? Color.YELLOW : Color.MAGENTA);
            g2.fillRect((int) x, (int) y, width, height);
        }
    }
}