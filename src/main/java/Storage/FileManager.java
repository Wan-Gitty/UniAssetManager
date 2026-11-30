package Storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;

public final class FileManager {
    private FileManager() {}
    public static ArrayList<String> readLines(String path) {
        Path file = Path.of(path);
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            if (Files.notExists(file)) Files.createFile(file);
            ArrayList<String> result = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8))
                if (!line.isBlank()) result.add(line.trim());
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + path + ": " + e.getMessage(), e);
        }
    }
    public static void writeLines(String path, ArrayList<String> lines) {
        Path file = Path.of(path);
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to write " + path + ": " + e.getMessage(), e);
        }
    }
    public static void initAllDataFiles() { readLines("data/borrowings.txt"); }
}
