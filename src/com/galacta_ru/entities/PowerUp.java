package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class PowerUp extends GameObject {
    public enum Type {
        TRIPLE_SHOT,
        EXTRA_LIFE
    }

    private final Type type;
    private final double fallSpeed = 120.0;

    public PowerUp(double x, double y, Type type) {
        super(x, y, 24, 24);
        this.type = type;
        loadSprite(type == Type.TRIPLE_SHOT ? "/sprites/powerup_triple.png" : "/sprites/powerup_life.png");
    }

    public void update(double dt) {
        y += fallSpeed * dt;
    }

    public Type getType() {
        return type;
    }

    @Override
    public void render(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2.setColor(type == Type.TRIPLE_SHOT ? Color.CYAN : Color.PINK);
            g2.fillOval((int) x, (int) y, width, height);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString(type == Type.TRIPLE_SHOT ? "T" : "+", (int) (x + 8), (int) (y + 16));
        }
    }
}