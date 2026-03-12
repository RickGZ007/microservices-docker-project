package com.microservices.users.controller;

import com.microservices.users.model.User;
import com.microservices.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "api-users",
                "version", "1.0.0",
                "endpoints", List.of(
                        "GET  /users",
                        "GET  /users/{id}",
                        "POST /users",
                        "PUT  /users/{id}",
                        "DELETE /users/{id}"
                )
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(required = false) String role) {
        List<User> users = role != null
                ? userService.findByRole(role)
                : userService.findAll();
        return ResponseEntity.ok(Map.of(
                "service", "api-users",
                "total", users.size(),
                "users", users
        ));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody User user) {
        try {
            User saved = userService.create(user);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Usuário criado com sucesso", "user", saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> fields) {
        try {
            User updated = userService.update(id, fields);
            return ResponseEntity.ok(Map.of("message", "Usuário atualizado", "user", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            userService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Usuário #" + id + " deletado com sucesso"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
