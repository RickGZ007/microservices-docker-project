package com.microservices.users.service;

import com.microservices.users.model.User;
import com.microservices.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    public List<User> findAll() {
        log.info("Buscando todos os usuários");
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        log.info("Buscando usuário por id: {}", id);
        return userRepository.findById(id);
    }

    @Transactional
    public User create(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email já cadastrado: " + user.getEmail());
        }
        log.info("Criando usuário: {}", user.getEmail());
        return userRepository.save(user);
    }

    @Transactional
    public User update(Long id, Map<String, Object> fields) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + id));

        if (fields.containsKey("name"))  user.setName((String) fields.get("name"));
        if (fields.containsKey("email")) user.setEmail((String) fields.get("email"));
        if (fields.containsKey("role"))  user.setRole(User.Role.valueOf(((String) fields.get("role")).toUpperCase()));

        log.info("Atualizando usuário id: {}", id);
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado: " + id);
        }
        log.info("Deletando usuário id: {}", id);
        userRepository.deleteById(id);
    }

    public List<User> findByRole(String role) {
        return userRepository.findByRole(User.Role.valueOf(role.toUpperCase()));
    }
}
