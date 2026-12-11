package com.galacta_ru.entities;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class PowerUp extends GameObject {
    public enum Type {
        TRIPLE_SHOT,
        QUINTUPLE_SHOT,
        EXTRA_LIFE
    }

    private final Type type;
    private final double fallSpeed = 120.0;

    public PowerUp(double x, double y, Type type) {
        super(x, y, 24, 24);
        this.type = type;
        loadSprite(getSpritePath(type));
    }

    private static String getSpritePath(Type type) {
        return switch (type) {
            case TRIPLE_SHOT -> "/sprites/powerup_triple.jpg";
            case QUINTUPLE_SHOT -> "/sprites/powerup_quintuple.jpg";
            case EXTRA_LIFE -> "/sprites/powerup_life.jpg";
        };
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
            Color bg = switch (type) {
                case TRIPLE_SHOT -> Color.CYAN;
                case QUINTUPLE_SHOT -> new Color(180, 90, 255);
                case EXTRA_LIFE -> Color.PINK;
            };
            String label = switch (type) {
                case TRIPLE_SHOT -> "T";
                case QUINTUPLE_SHOT -> "Q";
                case EXTRA_LIFE -> "+";
            };

            g2.setColor(bg);
            g2.fillOval((int) x, (int) y, width, height);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString(label, (int) (x + 8), (int) (y + 16));
        }
    }
}