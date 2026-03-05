package com.example.demo.service;

import com.example.demo.dto.UpdateUserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> findAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest req) {
        User u = getOrThrow(id);

        if (req.getUsername() != null && !req.getUsername().equals(u.getUsername())) {
            if (repo.existsByUsername(req.getUsername())) {
                throw new IllegalArgumentException("username already exists");
            }
            u.setUsername(req.getUsername());
        }

        if (req.getEmail() != null && !req.getEmail().equals(u.getEmail())) {
            if (repo.existsByEmail(req.getEmail())) {
                throw new IllegalArgumentException("email already exists");
            }
            u.setEmail(req.getEmail());
        }

        
        if (req.getPasswordHash() != null && !req.getPasswordHash().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.getPasswordHash()));
        }

        if (req.getRole() != null) {
            u.setRole(req.getRole());
        }

        if (req.getIsEnabled() != null) {
            u.setIsEnabled(req.getIsEnabled());
        }

        return toResponse(repo.save(u));
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("user not found");
        }
        repo.deleteById(id);
    }

    private User getOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("user not found"));
    }

    private UserResponse toResponse(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId();
        r.username = u.getUsername();
        r.email = u.getEmail();
        r.role = u.getRole();
        r.isEnabled = u.getIsEnabled();
        r.lastLoginAt = u.getLastLoginAt();
        r.createdAt = u.getCreatedAt();
        r.updatedAt = u.getUpdatedAt();
        return r;
    }
}