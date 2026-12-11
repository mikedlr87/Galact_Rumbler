package com.galacta_ru.core;

import com.galacta_ru.game.GameState;
import com.galacta_ru.ui.GameOverScreen;
import com.galacta_ru.ui.HudRenderer;
import com.galacta_ru.ui.MenuScreen;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {
    private final GameEngine engine;
    private final MenuScreen menuScreen;
    private final HudRenderer hudRenderer;
    private final GameOverScreen gameOverScreen;
    private final BufferedImage[] levelBackgrounds = new BufferedImage[3];

    private Timer renderTimer;
    private double bgScrollY = 0.0;
    private long lastFrameNs = System.nanoTime();

    public GamePanel(GameEngine engine, InputHandler inputHandler) {
        this.engine = engine;
        this.menuScreen = new MenuScreen();
        this.hudRenderer = new HudRenderer();
        this.gameOverScreen = new GameOverScreen();

        levelBackgrounds[0] = loadBackgroundImage("/sprites/bg_level1.png");
        levelBackgrounds[1] = loadBackgroundImage("/sprites/bg_level2.png");
        levelBackgrounds[2] = loadBackgroundImage("/sprites/bg_level3.png");

        setPreferredSize(new Dimension(engine.getWidth(), engine.getHeight()));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(inputHandler);
    }

    private BufferedImage loadBackgroundImage(String resourcePath) {
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null) {
                return ImageIO.read(url);
            }
            String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(normalized)) {
                if (is != null) {
                    return ImageIO.read(is);
                }
            }
            File localFile = new File("resources/" + normalized);
            if (!localFile.exists()) {
                localFile = new File("../resources/" + normalized);
            }
            if (localFile.exists()) {
                return ImageIO.read(localFile);
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    public void startRenderLoop() {
        lastFrameNs = System.nanoTime();
        renderTimer = new Timer(16, e -> {
            long now = System.nanoTime();
            double dt = (now - lastFrameNs) / 1_000_000_000.0;
            lastFrameNs = now;

            GameState st = engine.getState();
            if (st == GameState.PLAYING || st == GameState.MENU) {
                double scrollSpeed = 55.0 + engine.getWaveManager().getCurrentLevel() * 25.0;
                bgScrollY = (bgScrollY + scrollSpeed * dt) % getHeight();
            }
            repaint();
        });
        renderTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int levelIdx = Math.max(0, Math.min(2, engine.getWaveManager().getCurrentLevel() - 1));
        drawScrollingBackground(g2, levelIdx);

        GameState state = engine.getState();
        if (state == GameState.MENU) {
            menuScreen.render(g2, getWidth(), getHeight());
            return;
        }

        engine.render(g2);
        hudRenderer.render(g2, engine.getScoreManager(), engine.getWaveManager(), getWidth());

        if (state == GameState.PAUSED) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Monospaced", Font.BOLD, 36));
            String msg = "PAUSA (P / ESC)";
            int msgWidth = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2);
        } else if (state == GameState.GAME_OVER) {
            gameOverScreen.render(g2, engine.getScoreManager(), getWidth(), getHeight());
        } else if (state == GameState.VICTORY) {
            renderVictoryOverlay(g2);
        }
    }

    private void drawScrollingBackground(Graphics2D g2, int levelIdx) {
        int w = getWidth();
        int h = getHeight();
        int y1 = (int) Math.round(bgScrollY);
        int y2 = y1 - h;

        BufferedImage bg = levelBackgrounds[levelIdx];
        if (bg != null) {
            g2.drawImage(bg, 0, y1, w, h, null);
            g2.drawImage(bg, 0, y2, w, h, null);
            return;
        }

        // Respaldo visual con scroll continuo si aún no hay bg_levelX.png
        Color tint = switch (levelIdx) {
            case 0 -> new Color(26, 10, 32);
            case 1 -> new Color(8, 22, 42);
            default -> new Color(28, 12, 18);
        };
        g2.setColor(tint);
        g2.fillRect(0, 0, w, h);

        drawStarLayer(g2, y1, w, h, 0);
        drawStarLayer(g2, y2, w, h, 1);
    }

    private void drawStarLayer(Graphics2D g2, int offsetY, int w, int h, int seedOffset) {
        g2.setColor(new Color(225, 235, 255, 165));
        for (int i = 0; i < 45; i++) {
            int sx = ((i * 97 + seedOffset * 41) % w + w) % w;
            int sy = offsetY + ((i * 61 + seedOffset * 29) % h);
            g2.fillRect(sx, sy, 2, 2);
        }
    }

    private void renderVictoryOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(Color.CYAN);
        g2.setFont(new Font("Monospaced", Font.BOLD, 42));
        String title = "NIVELES COMPLETADOS";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (getWidth() - tw) / 2, getHeight() / 2 - 45);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        String pts = "PUNTUACION FINAL: " + engine.getScoreManager().getScore();
        int pw = g2.getFontMetrics().stringWidth(pts);
        g2.drawString(pts, (getWidth() - pw) / 2, getHeight() / 2 + 5);

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        String retry = "PRESIONA ENTER PARA JUGAR DE NUEVO";
        int rw = g2.getFontMetrics().stringWidth(retry);
        g2.drawString(retry, (getWidth() - rw) / 2, getHeight() / 2 + 55);
    }
}