package com.noter;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NoteService {

    public record NoteInfo(String name, String lastModified) {}

    private static final Path VAULT_DIR =
            Path.of(System.getProperty("user.dir"), "notes");
    private static final DateTimeFormatter MOD_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public NoteService() throws IOException {
        Files.createDirectories(VAULT_DIR);
    }

    public List<NoteInfo> list() throws IOException {
        List<NoteInfo> notes = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(VAULT_DIR)) {
            for (Path file : stream) {
                if (Files.isRegularFile(file)) {
                    LocalDateTime modTime = LocalDateTime.ofInstant(
                            Files.getLastModifiedTime(file).toInstant(),
                            ZoneId.systemDefault());
                    notes.add(new NoteInfo(file.getFileName().toString(),
                            "Last Modified: " + MOD_TIME_FORMAT.format(modTime)));
                }
            }
        }
        notes.sort(Comparator.comparing(NoteInfo::name));
        return notes;
    }

    /**
     * Creates a new note file. Returns the created file name, or null if it already exists.
     */
    public String create(String rawName) throws IOException {
        String name = sanitize(rawName);
        if (name == null) {
            throw new IllegalArgumentException("Invalid note name");
        }
        if (!name.endsWith(".md")) {
            name += ".md";
        }
        Path file = VAULT_DIR.resolve(name);
        if (Files.exists(file)) {
            return null;
        }
        Files.createFile(file);
        return name;
    }

    public String read(String name) throws IOException {
        return Files.readString(resolve(name));
    }

    public void write(String name, String content) throws IOException {
        Files.writeString(resolve(name), content);
    }

    public void delete(String name) throws IOException {
        Files.deleteIfExists(resolve(name));
    }

    private Path resolve(String name) {
        String safe = sanitize(name);
        if (safe == null) {
            throw new IllegalArgumentException("Invalid note name");
        }
        return VAULT_DIR.resolve(safe);
    }

    private String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String clean = name.replace('\\', '/');
        if (clean.contains("..") || clean.contains("/")) {
            return null;
        }
        return clean.trim();
    }
}
