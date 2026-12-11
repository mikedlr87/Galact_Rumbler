package com.galacta_ru.game;

import com.galacta_ru.core.SoundManager;
import com.galacta_ru.entities.BossEnemy;
import com.galacta_ru.entities.LilEnemy;
import com.galacta_ru.entities.MedEnemy;
import com.galacta_ru.entities.Player;
import com.galacta_ru.entities.PowerUp;
import com.galacta_ru.entities.Projectile;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CollisionSystem {
    public void resolveCollisions(
            Player player,
            List<LilEnemy> lilEnemies,
            List<MedEnemy> medEnemies,
            List<BossEnemy> bossEnemies,
            List<Projectile> projectiles,
            List<PowerUp> powerUps,
            ScoreManager scoreManager,
            SoundManager soundManager,
            Random random
    ) {
        Rectangle playerBounds = player.getBounds();

        // 1. Proyectiles vs objetivos
        for (Projectile p : projectiles) {
            if (!p.isActive()) {
                continue;
            }
            Rectangle pBounds = p.getBounds();

            if (p.isFromPlayer()) {
                for (LilEnemy e : lilEnemies) {
                    if (e.isActive() && pBounds.intersects(e.getBounds())) {
                        p.setActive(false);
                        e.takeDamage(1);
                        if (!e.isActive()) {
                            scoreManager.addPoints(e.getPoints());
                            soundManager.play("explosion");
                            maybeDropPowerUp(e.getCenterX(), e.getCenterY(), player, powerUps, random);
                        }
                        break;
                    }
                }
                if (!p.isActive()) continue;

                for (MedEnemy e : medEnemies) {
                    if (e.isActive() && pBounds.intersects(e.getBounds())) {
                        p.setActive(false);
                        e.takeDamage(1);
                        if (!e.isActive()) {
                            scoreManager.addPoints(e.getPoints());
                            soundManager.play("explosion");
                            maybeDropPowerUp(e.getCenterX(), e.getCenterY(), player, powerUps, random);
                        }
                        break;
                    }
                }
                if (!p.isActive()) continue;

                for (BossEnemy e : bossEnemies) {
                    if (e.isActive() && pBounds.intersects(e.getBounds())) {
                        p.setActive(false);
                        e.takeDamage(1);
                        if (!e.isActive()) {
                            scoreManager.addPoints(e.getPoints());
                            soundManager.play("explosion");
                            maybeDropPowerUp(e.getCenterX(), e.getCenterY(), player, powerUps, random);
                        }
                        break;
                    }
                }
            } else {
                if (player.isActive() && !player.isInvulnerable() && pBounds.intersects(playerBounds)) {
                    p.setActive(false);
                    hitPlayer(player, scoreManager, soundManager);
                }
            }
        }

       
        for (PowerUp pu : powerUps) {
            if (pu.isActive() && player.isActive() && pu.getBounds().intersects(playerBounds)) {
                pu.setActive(false);
                switch (pu.getType()) {
                    case TRIPLE_SHOT -> player.activateTripleShot(8.0);
                    case QUINTUPLE_SHOT -> player.activateQuintupleShot(8.0);
                    case EXTRA_LIFE -> scoreManager.addLife();
                }
            }
        }

       
        if (player.isActive() && !player.isInvulnerable()) {
            for (LilEnemy e : lilEnemies) {
                if (e.isActive() && e.getBounds().intersects(playerBounds)) {
                    e.setActive(false);
                    hitPlayer(player, scoreManager, soundManager);
                    break;
                }
            }
        }
        if (player.isActive() && !player.isInvulnerable()) {
            for (MedEnemy e : medEnemies) {
                if (e.isActive() && e.getBounds().intersects(playerBounds)) {
                    e.setActive(false);
                    hitPlayer(player, scoreManager, soundManager);
                    break;
                }
            }
        }
        if (player.isActive() && !player.isInvulnerable()) {
            for (BossEnemy e : bossEnemies) {
                if (e.isActive() && e.getBounds().intersects(playerBounds)) {
                    hitPlayer(player, scoreManager, soundManager);
                    break;
                }
            }
        }
    }

    private void hitPlayer(Player player, ScoreManager scoreManager, SoundManager soundManager) {
        soundManager.play("explosion");
        scoreManager.loseLife();
        player.makeInvulnerable(2.0);
        if (scoreManager.getLives() <= 0) {
            player.setActive(false);
        }
    }

    private void maybeDropPowerUp(double cx, double cy, Player player, List<PowerUp> powerUps, Random random) {
        if (random.nextDouble() < 0.24) {
            List<PowerUp.Type> pool = new ArrayList<>();
            pool.add(PowerUp.Type.TRIPLE_SHOT);
            pool.add(PowerUp.Type.EXTRA_LIFE);

            if (player.hasTripleShot()) {
                pool.add(PowerUp.Type.QUINTUPLE_SHOT);
            }

            PowerUp.Type chosen = pool.get(random.nextInt(pool.size()));
            powerUps.add(new PowerUp(cx - 12, cy - 12, chosen));
        }
    }
}