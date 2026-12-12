package com.galacta_ru.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScoreBoardStorage {
    public static final int MAX_ENTRIES = 10;
    public static final int MAX_TAG_LENGTH = 16;
    private static final String FILE_NAME = "scores.dat";

    public static class ScoreEntry {
        private final String playerTag;
        private final int score;
        private final int levelReached;
        private final long timestampMillis;

        public ScoreEntry(String playerTag, int score, int levelReached, long timestampMillis) {
            this.playerTag = playerTag;
            this.score = score;
            this.levelReached = levelReached;
            this.timestampMillis = timestampMillis;
        }

        public String getPlayerTag() {
            return playerTag;
        }

        public int getScore() {
            return score;
        }

        public int getLevelReached() {
            return levelReached;
        }

        public long getTimestampMillis() {
            return timestampMillis;
        }
    }

    private final Path binaryFilePath;

    public ScoreBoardStorage() {
        this.binaryFilePath = resolveStorageFile();
    }

    private Path resolveStorageFile() {
        Path directSrcPackage = Paths.get("src", "com", "galacta_ru", FILE_NAME).toAbsolutePath().normalize();
        if (directSrcPackage.getParent() != null && directSrcPackage.getParent().toFile().exists()) {
            return directSrcPackage;
        }

        Path nestedSrcPackage = Paths.get("Galact_Rumbler", "src", "com", "galacta_ru", FILE_NAME)
                .toAbsolutePath().normalize();
        if (nestedSrcPackage.getParent() != null && nestedSrcPackage.getParent().toFile().exists()) {
            return nestedSrcPackage;
        }

        return Paths.get(FILE_NAME).toAbsolutePath().normalize();
    }

    public Path getBinaryFilePath() {
        return binaryFilePath;
    }

    public List<ScoreEntry> loadScores() {
        List<ScoreEntry> entries = new ArrayList<>();
        File file = binaryFilePath.toFile();
        if (!file.exists() || !file.isFile() || file.length() == 0) {
            return entries;
        }

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            int count = in.readInt();
            if (count < 0) {
                return entries;
            }
            int safeCount = Math.min(count, 1000);
            for (int i = 0; i < safeCount; i++) {
                String tag = in.readUTF();
                int score = in.readInt();
                int level = in.readInt();
                long ts = in.readLong();
                entries.add(new ScoreEntry(sanitizeTag(tag), score, Math.max(1, level), ts));
            }
        } catch (EOFException ignored) {
        } catch (IOException e) {
            System.err.println("[Error leyendo tabla binaria de scores en " + binaryFilePath + "]: " + e.getMessage());
        }

        sortAndTrim(entries);
        return entries;
    }

    public void saveScores(List<ScoreEntry> entries) {
        List<ScoreEntry> copy = new ArrayList<>(entries);
        sortAndTrim(copy);

        File file = binaryFilePath.toFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            System.err.println("[No se pudo crear el directorio para scores]: " + parent.getAbsolutePath());
            return;
        }

        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            out.writeInt(copy.size());
            for (ScoreEntry entry : copy) {
                out.writeUTF(sanitizeTag(entry.getPlayerTag()));
                out.writeInt(entry.getScore());
                out.writeInt(entry.getLevelReached());
                out.writeLong(entry.getTimestampMillis());
            }
            out.flush();
        } catch (IOException e) {
            System.err.println("[Error guardando tabla binaria de scores en " + binaryFilePath + "]: " + e.getMessage());
        }
    }

    public List<ScoreEntry> recordScore(String playerTag, int score, int levelReached) {
        List<ScoreEntry> entries = loadScores();
        if (score > 0) {
            entries.add(new ScoreEntry(
                    sanitizeTag(playerTag),
                    score,
                    Math.max(1, levelReached),
                    System.currentTimeMillis()
            ));
            saveScores(entries);
            return loadScores();
        }
        return entries;
    }

    public int getTopScore() {
        List<ScoreEntry> entries = loadScores();
        return entries.isEmpty() ? 0 : entries.get(0).getScore();
    }

    private String sanitizeTag(String rawTag) {
        if (rawTag == null || rawTag.isBlank()) {
            return "PILOTO";
        }
        String trimmed = rawTag.trim();
        return trimmed.length() > MAX_TAG_LENGTH ? trimmed.substring(0, MAX_TAG_LENGTH) : trimmed;
    }

    private void sortAndTrim(List<ScoreEntry> entries) {
        entries.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed()
                .thenComparingLong(ScoreEntry::getTimestampMillis));
        if (entries.size() > MAX_ENTRIES) {
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }
    }
}