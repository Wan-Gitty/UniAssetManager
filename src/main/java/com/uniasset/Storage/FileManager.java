package com.uniasset.Storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;

public final class FileManager {

    public static final String USERS_FILE       = "data/users.txt";
    public static final String ASSETS_FILE      = "data/assets.txt";
    public static final String BORROWINGS_FILE  = "data/borrowings.txt";
    public static final String MAINTENANCE_FILE = "data/maintenance.txt";

    private FileManager() { }

    public static void ensureFileExists(String filePath) {
        Path file = Path.of(filePath);
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            if (Files.notExists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create " + filePath + ": " + e.getMessage(), e);
        }
    }

    public static ArrayList<String> readLines(String path) {
        ensureFileExists(path);
        ArrayList<String> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(Path.of(path), StandardCharsets.UTF_8)) {
                if (!line.isBlank()) result.add(line.trim());
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + path + ": " + e.getMessage(), e);
        }
    }

    public static void writeLines(String path, ArrayList<String> lines) {
        ensureFileExists(path);
        try {
            Files.write(Path.of(path), lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to write " + path + ": " + e.getMessage(), e);
        }
    }

    public static void initAllDataFiles() {
        ensureFileExists(USERS_FILE);
        ensureFileExists(ASSETS_FILE);
        ensureFileExists(BORROWINGS_FILE);
        ensureFileExists(MAINTENANCE_FILE);
    }

    public static boolean backupDataFiles(String backupFolder) {
        initAllDataFiles();
        Path folder = Path.of(backupFolder);
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            System.out.println("Backup failed: " + e.getMessage());
            return false;
        }

        String[] files = { USERS_FILE, ASSETS_FILE, BORROWINGS_FILE, MAINTENANCE_FILE };
        boolean allOk = true;
        for (String path : files) {
            Path source = Path.of(path);
            Path target = folder.resolve(source.getFileName());
            try {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.out.println("Backup failed for " + path + ": " + e.getMessage());
                allOk = false;
            }
        }
        return allOk;
    }

    public static boolean backupDataFiles() {
        return backupDataFiles("data/backup_" + LocalDate.now());
    }
}
