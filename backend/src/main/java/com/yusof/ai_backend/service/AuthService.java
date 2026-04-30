package com.yusof.ai_backend.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.yusof.ai_backend.repository.UserRepository;
import com.yusof.ai_backend.model.User;
import com.yusof.ai_backend.exception.CustomException;

@Service
public class AuthService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;

    public AuthService(UserRepository repo, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public User register(String email, String password) {

        if (repo.findByEmail(email).isPresent()) {
            throw new CustomException("User exists");
        }

        User u = new User();
        u.setEmail(email);
        u.setPassword(encoder.encode(password));

        return repo.save(u);
    }

    public User login(String email, String password) {

        User u = repo.findByEmail(email)
                .orElseThrow(() -> new CustomException("User not found"));

        if (!encoder.matches(password, u.getPassword())) {
            throw new CustomException("Wrong password");
        }

        return u;
    }
}