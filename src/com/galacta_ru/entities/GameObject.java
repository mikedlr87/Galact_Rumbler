package com.galacta_ru.entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

public abstract class GameObject {
    protected double x;
    protected double y;
    protected int width;
    protected int height;
    protected boolean active = true;
    protected BufferedImage sprite;

    public GameObject(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    protected void loadSprite(String resourcePath) {
        sprite = null;

       
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null) {
                sprite = ImageIO.read(url);
                return;
            }
            try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
                if (is != null) {
                    sprite = ImageIO.read(is);
                    return;
                }
            }
        } catch (IOException ignored) {
        }

        
        String relativePath = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        Path[] candidates = new Path[] {
            Paths.get("resources").resolve(relativePath),
            Paths.get("Galact_Rumbler", "resources").resolve(relativePath)
        };

        for (Path candidate : candidates) {
            File file = candidate.toFile();
            if (file.exists() && file.isFile()) {
                try {
                    sprite = ImageIO.read(file);
                    if (sprite != null) {
                        return;
                    }
                } catch (IOException e) {
                    System.err.println("[Error al leer sprite en disco]: " + file.getPath() + " -> " + e.getMessage());
                }
            }
        }

        System.err.println("[Sprite no encontrado]: " + resourcePath);
    }

    public abstract void render(Graphics2D g2);

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getCenterX() {
        return x + width / 2.0;
    }

    public double getCenterY() {
        return y + height / 2.0;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}