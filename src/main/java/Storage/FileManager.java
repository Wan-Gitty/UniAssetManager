package Storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileManager {

    public static final String USERS_FILE       = "data/users.txt";
    public static final String ASSETS_FILE      = "data/assets.txt";
    public static final String BORROWINGS_FILE  = "data/borrowings.txt";
    public static final String MAINTENANCE_FILE = "data/maintenance.txt";

    private FileManager() { }

    public static void ensureFileExists(String filePath) {
        File file = new File(filePath);
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Could not create file " + filePath + ": " + e.getMessage());
        }
    }

    public static ArrayList<String> readLines(String filePath) {
        ensureFileExists(filePath);
        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading " + filePath + ": " + e.getMessage());
        }
        return lines;
    }

    public static void writeLines(String filePath, ArrayList<String> lines) {
        ensureFileExists(filePath);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing " + filePath + ": " + e.getMessage());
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
        File folder = new File(backupFolder);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String[] files = { USERS_FILE, ASSETS_FILE, BORROWINGS_FILE, MAINTENANCE_FILE };
        boolean allOk = true;
        for (String path : files) {
            File source = new File(path);
            File target = new File(folder, source.getName());
            try {
                Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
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
