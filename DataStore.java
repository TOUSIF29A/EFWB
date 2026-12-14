package service;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import exception.DataStorageException;

/**
 * Low-level FILE HANDLING helper. All data lives in plain UTF-8 text files
 * (one record per line, fields separated by '|') inside the "efwb_data" folder.
 */
public final class DataStore {
    private static Path dir = Paths.get("efwb_data");

    private DataStore() { }

    public static Path getDir() { return dir; }
    public static void setDir(Path newDir) { dir = newDir; }

    // ---------- record encoding ----------
    public static String join(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append('|');
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    public static String[] split(String line) {
        String[] parts = line.split("\\|", -1);
        for (int i = 0; i < parts.length; i++) parts[i] = unescape(parts[i]);
        return parts;
    }

    private static String escape(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '\\': b.append("\\\\"); break;
                case '|': b.append("\\p"); break;
                case '\n': b.append("\\n"); break;
                case '\r': break;
                default: b.append(c);
            }
        }
        return b.toString();
    }

    private static String unescape(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                b.append(n == 'p' ? '|' : n == 'n' ? '\n' : n);
            } else b.append(c);
        }
        return b.toString();
    }

    // ---------- file access ----------
    public static List<String> readLines(String fileName) throws DataStorageException {
        Path file = dir.resolve(fileName);
        if (!Files.exists(file)) return new ArrayList<>();
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataStorageException("Could not read " + fileName + ": " + e.getMessage(), e);
        }
    }

    public static void writeLines(String fileName, List<String> lines) throws DataStorageException {
        try {
            Files.createDirectories(dir);
            Path tmp = dir.resolve(fileName + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataStorageException("Could not save " + fileName + ": " + e.getMessage(), e);
        }
    }

    public static Properties readProps(String fileName) throws DataStorageException {
        Properties p = new Properties();
        Path file = dir.resolve(fileName);
        if (!Files.exists(file)) return p;
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            throw new DataStorageException("Could not read " + fileName + ": " + e.getMessage(), e);
        }
        return p;
    }

    public static void writeProps(String fileName, Properties p) throws DataStorageException {
        try {
            Files.createDirectories(dir);
            try (Writer w = Files.newBufferedWriter(dir.resolve(fileName), StandardCharsets.UTF_8)) {
                p.store(w, "EFWB settings");
            }
        } catch (IOException e) {
            throw new DataStorageException("Could not save " + fileName + ": " + e.getMessage(), e);
        }
    }
}
