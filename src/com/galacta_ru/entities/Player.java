package com.galacta_ru.entities;

import com.galacta_ru.core.InputHandler;
import java.awt.Color;
import java.awt.Graphics2D;

public class Player extends GameObject {
    private final double speed;
    private final int screenWidth;
    private final int screenHeight;
    private double shootCooldown = 0.0;
    private final double shootInterval = 0.20;
    private double tripleShotTimer = 0.0;
    private double quintupleShotTimer = 0.0;
    private double invulnerableTimer = 0.0;

    public Player(
            double x,
            double y,
            int width,
            int height,
            double speed,
            int screenWidth,
            int screenHeight
    ) {
        super(x, y, width, height);
        this.speed = speed;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        loadSprite("/sprites/player.png");
    }

    public void update(double dt, InputHandler input) {
        if (shootCooldown > 0) {
            shootCooldown = Math.max(0.0, shootCooldown - dt);
        }
        if (tripleShotTimer > 0) {
            tripleShotTimer = Math.max(0.0, tripleShotTimer - dt);
        }
        if (quintupleShotTimer > 0) {
            quintupleShotTimer = Math.max(0.0, quintupleShotTimer - dt);
        }
        if (invulnerableTimer > 0) {
            invulnerableTimer = Math.max(0.0, invulnerableTimer - dt);
        }

        double dx = 0.0;
        double dy = 0.0;

        if (input.isLeftPressed()) dx -= 1.0;
        if (input.isRightPressed()) dx += 1.0;
        if (input.isUpPressed()) dy -= 1.0;
        if (input.isDownPressed()) dy += 1.0;

        if (dx != 0.0 && dy != 0.0) {
            double invSqrt2 = 1.0 / Math.sqrt(2.0);
            dx *= invSqrt2;
            dy *= invSqrt2;
        }

        x += dx * speed * dt;
        y += dy * speed * dt;

        if (x < 10) {
            x = 10;
        } else if (x + width > screenWidth - 10) {
            x = screenWidth - 10 - width;
        }

        int minTopY = 40;
        int maxBottomY = screenHeight - height - 10;
        if (y < minTopY) {
            y = minTopY;
        } else if (y > maxBottomY) {
            y = maxBottomY;
        }
    }

    public boolean canShoot() {
        return shootCooldown <= 0.0;
    }

    public void triggerShotCooldown() {
        shootCooldown = shootInterval;
    }

    public boolean hasTripleShot() {
        return tripleShotTimer > 0.0;
    }

    public double getTripleShotTimer() {
        return tripleShotTimer;
    }

    public void activateTripleShot(double durationSeconds) {
        tripleShotTimer = Math.max(tripleShotTimer, durationSeconds);
    }

    public boolean hasQuintupleShot() {
        return quintupleShotTimer > 0.0;
    }

    public double getQuintupleShotTimer() {
        return quintupleShotTimer;
    }

    public void activateQuintupleShot(double durationSeconds) {
        quintupleShotTimer = Math.max(quintupleShotTimer, durationSeconds);
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0.0;
    }

    public void makeInvulnerable(double durationSeconds) {
        invulnerableTimer = Math.max(invulnerableTimer, durationSeconds);
    }

    @Override
    public void render(Graphics2D g2) {
        if (invulnerableTimer > 0.0 && ((int) (invulnerableTimer * 15) % 2 == 0)) {
            return;
        }

        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2.setColor(hasQuintupleShot() ? new Color(180, 90, 255) : Color.CYAN);
            int[] px = {(int) (x + width / 2.0), (int) x, (int) (x + width)};
            int[] py = {(int) y, (int) (y + height), (int) (y + height)};
            g2.fillPolygon(px, py, 3);
        }
    }
}