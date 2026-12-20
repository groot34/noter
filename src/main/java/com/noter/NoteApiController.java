package com.noter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
public class NoteApiController {

    private final NoteService service;

    public NoteApiController(NoteService service) {
        this.service = service;
    }

    @GetMapping("/api/notes")
    public List<NoteService.NoteInfo> listNotes() throws IOException {
        return service.list();
    }

    @PostMapping("/api/notes")
    public ResponseEntity<?> createNote(@RequestBody Map<String, String> body) throws IOException {
        String created;
        try {
            created = service.create(body.getOrDefault("name", ""));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        if (created == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Note already exists"));
        }
        return ResponseEntity.ok(Map.of("name", created));
    }

    @GetMapping("/api/notes/{name}/content")
    public ResponseEntity<?> readNote(@PathVariable String name) throws IOException {
        try {
            return ResponseEntity.ok(Map.of("content", service.read(name)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (java.nio.file.NoSuchFileException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/api/notes/{name}")
    public ResponseEntity<?> saveNote(@PathVariable String name,
                                      @RequestBody Map<String, String> body) throws IOException {
        try {
            service.write(name, body.getOrDefault("content", ""));
            return ResponseEntity.ok(Map.of("saved", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/api/notes/{name}")
    public ResponseEntity<?> deleteNote(@PathVariable String name) throws IOException {
        try {
            service.delete(name);
            return ResponseEntity.ok(Map.of("deleted", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
