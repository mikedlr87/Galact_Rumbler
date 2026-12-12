package com.galacta_ru.core;

import com.galacta_ru.entities.BossEnemy;
import com.galacta_ru.entities.LilEnemy;
import com.galacta_ru.entities.MedEnemy;
import com.galacta_ru.entities.Player;
import com.galacta_ru.entities.PowerUp;
import com.galacta_ru.entities.Projectile;
import com.galacta_ru.game.CollisionSystem;
import com.galacta_ru.game.GameState;
import com.galacta_ru.game.ScoreManager;
import com.galacta_ru.game.WaveManager;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameEngine implements Runnable {
    private final int width;
    private final int height;
    private final InputHandler input;
    private final SoundManager soundManager;
    private final ScoreManager scoreManager;
    private final WaveManager waveManager;
    private final CollisionSystem collisionSystem;
    private final Object stateLock = new Object();

    private GameState state = GameState.MENU;
    private Player player;
    private final List<LilEnemy> lilEnemies = new ArrayList<>();
    private final List<MedEnemy> medEnemies = new ArrayList<>();
    private final List<BossEnemy> bossEnemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();

    private final Random random = new Random();
    private Thread gameThread;
    private volatile boolean running = false;
    private double enemyShootTimer = 0.0;
    private boolean matchScoreRecorded = false;

    public GameEngine(int width, int height, InputHandler input) {
        this.width = width;
        this.height = height;
        this.input = input;
        this.soundManager = new SoundManager();
        this.scoreManager = new ScoreManager();
        this.waveManager = new WaveManager();
        this.collisionSystem = new CollisionSystem();

        soundManager.loadMusic("/sounds/bgm.wav");
        soundManager.loadSound("shoot", "/sounds/shoot.wav");
        soundManager.loadSound("explosion", "/sounds/explosion.wav");
        soundManager.loadSound("wave_clear", "/sounds/wave_clear.wav");
        soundManager.loadSound("death", "/sounds/death.wav");
        soundManager.loadSound("victory", "/sounds/victory.wav");

        resetMatch();
        state = GameState.MENU;
        soundManager.stopMusic();
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        gameThread = new Thread(this, "GalactRumbler-Loop");
        gameThread.start();
    }

    public void stop() {
        running = false;
        soundManager.stopMusic();
    }

    public void startNewGame() {
        synchronized (stateLock) {
            resetMatch();
            state = GameState.PLAYING;
            soundManager.restartMusic();
        }
    }

    private void resetMatch() {
        scoreManager.reset();
        waveManager.reset();
        enemyShootTimer = 0.0;
        matchScoreRecorded = false;
        lilEnemies.clear();
        medEnemies.clear();
        bossEnemies.clear();
        projectiles.clear();
        powerUps.clear();

        player = new Player(width / 2.0 - 20, height - 70, 40, 32, 320.0, width, height);
        spawnCurrentWave();
    }

    private void spawnCurrentWave() {
        waveManager.spawnWave(width, lilEnemies, medEnemies, bossEnemies);
    }

    @Override
    public void run() {
        final double targetFps = 60.0;
        final double nsPerTick = 1_000_000_000.0 / targetFps;
        long lastTime = System.nanoTime();
        double delta = 0.0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;

            while (delta >= 1.0) {
                update(1.0 / targetFps);
                delta--;
            }

            java.util.concurrent.locks.LockSupport.parkNanos(2_000_000L);
        }
    }

    public void update(double dt) {
        synchronized (stateLock) {
            if (input.consumePauseJustToggled()) {
                if (state == GameState.PLAYING) {
                    state = GameState.PAUSED;
                    soundManager.pauseMusic();
                } else if (state == GameState.PAUSED) {
                    state = GameState.PLAYING;
                    soundManager.loopMusic();
                }
            }

            if (state == GameState.MENU) {
                if (input.consumeEnterJustPressed()) {
                    resetMatch();
                    state = GameState.PLAYING;
                    soundManager.restartMusic();
                }
                return;
            }

            if (state == GameState.GAME_OVER || state == GameState.VICTORY) {
                if (input.consumeEnterJustPressed()) {
                    resetMatch();
                    state = GameState.PLAYING;
                    soundManager.restartMusic();
                }
                return;
            }

            if (state == GameState.PAUSED) {
                return;
            }

            soundManager.loopMusic();
            player.update(dt, input);

            if (input.isShootPressed() && player.canShoot()) {
                player.triggerShotCooldown();
                soundManager.play("shoot");

                double px = player.getCenterX() - 3;
                double py = player.getY() - 10;

                if (player.hasQuintupleShot()) {
                    projectiles.add(new Projectile(px, py, 6, 14, -520, 0, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -510, -90, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -510, 90, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -490, -180, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -490, 180, true));
                } else if (player.hasTripleShot()) {
                    projectiles.add(new Projectile(px, py, 6, 14, -520, 0, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -500, -110, true));
                    projectiles.add(new Projectile(px, py, 6, 14, -500, 110, true));
                } else {
                    projectiles.add(new Projectile(px, py, 6, 14, -520, 0, true));
                }
            }

            for (LilEnemy e : lilEnemies) {
                e.update(dt, width);
            }
            for (MedEnemy e : medEnemies) {
                e.update(dt, width);
            }
            for (BossEnemy e : bossEnemies) {
                e.update(dt, width);
            }

            enemyShootTimer += dt;
            double shootInterval = Math.max(0.45, 1.35 - (waveManager.getCurrentLevel() - 1) * 0.25 - (waveManager.getWaveInLevel() - 1) * 0.1);
            if (enemyShootTimer >= shootInterval) {
                enemyShootTimer = 0.0;
                triggerEnemyShot();
            }

            Iterator<Projectile> projIt = projectiles.iterator();
            while (projIt.hasNext()) {
                Projectile p = projIt.next();
                p.update(dt);
                if (!p.isActive() || p.getY() < -30 || p.getY() > height + 30) {
                    projIt.remove();
                }
            }

            Iterator<PowerUp> puIt = powerUps.iterator();
            while (puIt.hasNext()) {
                PowerUp pu = puIt.next();
                pu.update(dt);
                if (!pu.isActive() || pu.getY() > height + 30) {
                    puIt.remove();
                }
            }

            collisionSystem.resolveCollisions(
                    player,
                    lilEnemies,
                    medEnemies,
                    bossEnemies,
                    projectiles,
                    powerUps,
                    scoreManager,
                    soundManager,
                    random
            );

            lilEnemies.removeIf(e -> !e.isActive());
            medEnemies.removeIf(e -> !e.isActive());
            bossEnemies.removeIf(e -> !e.isActive());

            if (!player.isActive() || scoreManager.getLives() <= 0) {
                state = GameState.GAME_OVER;
                if (!matchScoreRecorded) {
                    matchScoreRecorded = true;
                    scoreManager.recordMatchScore("JUGADOR", waveManager.getCurrentLevel());
                }
                soundManager.stopMusic();
                soundManager.play("death");
                return;
            }

            if (lilEnemies.isEmpty() && medEnemies.isEmpty() && bossEnemies.isEmpty()) {
                boolean campaignCompleted = waveManager.advance();
                if (campaignCompleted) {
                    state = GameState.VICTORY;
                    if (!matchScoreRecorded) {
                        matchScoreRecorded = true;
                        scoreManager.recordMatchScore("JUGADOR", waveManager.getCurrentLevel());
                    }
                    soundManager.stopMusic();
                    soundManager.play("victory");
                } else {
                    soundManager.play("wave_clear");
                    spawnCurrentWave();
                }
            }
        }
    }

    private void triggerEnemyShot() {
        List<double[]> shooters = new ArrayList<>();
        for (LilEnemy e : lilEnemies) {
            if (e.isActive()) shooters.add(new double[]{e.getCenterX(), e.getY() + e.getHeight()});
        }
        for (MedEnemy e : medEnemies) {
            if (e.isActive()) shooters.add(new double[]{e.getCenterX(), e.getY() + e.getHeight()});
        }
        for (BossEnemy e : bossEnemies) {
            if (e.isActive()) shooters.add(new double[]{e.getCenterX(), e.getY() + e.getHeight()});
        }

        if (!shooters.isEmpty()) {
            double[] pos = shooters.get(random.nextInt(shooters.size()));
            projectiles.add(new Projectile(pos[0] - 3, pos[1], 6, 14, 280, 0, false));
        }
    }

    public void render(Graphics2D g2) {
        synchronized (stateLock) {
            if (state == GameState.MENU) {
                return;
            }

            for (PowerUp pu : powerUps) {
                pu.render(g2);
            }
            for (LilEnemy e : lilEnemies) {
                e.render(g2);
            }
            for (MedEnemy e : medEnemies) {
                e.render(g2);
            }
            for (BossEnemy e : bossEnemies) {
                e.render(g2);
            }
            if (player != null && player.isActive()) {
                player.render(g2);
            }
            for (Projectile p : projectiles) {
                p.render(g2);
            }
        }
    }

    public GameState getState() {
        synchronized (stateLock) {
            return state;
        }
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}