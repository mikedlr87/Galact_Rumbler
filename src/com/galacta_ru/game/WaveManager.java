package com.galacta_ru.game;

import com.galacta_ru.entities.BossEnemy;
import com.galacta_ru.entities.LilEnemy;
import com.galacta_ru.entities.MedEnemy;
import java.util.List;

public class WaveManager {
    public static final int MAX_LEVELS = 3;

    private int currentLevel = 1;
    private int waveInLevel = 1;
    private final int wavesPerLevel = 2;

    public void reset() {
        currentLevel = 1;
        waveInLevel = 1;
    }

    /**
     * Avanza de oleada o de nivel.
     * @return true si ya se completaron todos los niveles (victoria).
     */
    public boolean advance() {
        if (waveInLevel < wavesPerLevel) {
            waveInLevel++;
            return false;
        }
        if (currentLevel < MAX_LEVELS) {
            currentLevel++;
            waveInLevel = 1;
            return false;
        }
        return true;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getWaveInLevel() {
        return waveInLevel;
    }

    public String getLevelTitle() {
        return switch (currentLevel) {
            case 1 -> "NV.1 cinex a las 8 de la noche";
            case 2 -> "NV.2 cobradores de impuestos";
            default -> "NV.3 la casa de tu ex";
        };
    }

    public void spawnWave(
            int screenWidth,
            List<LilEnemy> lilEnemies,
            List<MedEnemy> medEnemies,
            List<BossEnemy> bossEnemies
    ) {
        lilEnemies.clear();
        medEnemies.clear();
        bossEnemies.clear();

        boolean isBossWave = (waveInLevel == wavesPerLevel);

        if (isBossWave) {
            int bossCount = (currentLevel == 3) ? 2 : 1;
            double spacing = screenWidth / (bossCount + 1.0);
            for (int i = 0; i < bossCount; i++) {
                double bx = spacing * (i + 1) - 36;
                int hp = 8 + currentLevel * 6;
                bossEnemies.add(new BossEnemy(bx, 70, 72, 48, hp, i * Math.PI));
            }
        }

        int medCount = 4 + currentLevel;
        double medSpacing = (screenWidth - 160.0) / medCount;
        for (int i = 0; i < medCount; i++) {
            double mx = 80 + i * medSpacing;
            medEnemies.add(new MedEnemy(mx, isBossWave ? 135 : 95, 36, 28, i * 0.75, currentLevel));
        }

        int lilCount = 6 + currentLevel;
        double lilSpacing = (screenWidth - 140.0) / lilCount;
        for (int i = 0; i < lilCount; i++) {
            double lx = 70 + i * lilSpacing;
            lilEnemies.add(new LilEnemy(lx, isBossWave ? 185 : 150, 30, 24, i * 0.55, currentLevel));
        }
    }
}