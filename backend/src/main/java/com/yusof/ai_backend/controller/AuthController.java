package com.yusof.ai_backend.controller;


import org.springframework.web.bind.annotation.*;
import com.yusof.ai_backend.service.AuthService;
import com.yusof.ai_backend.security.JwtUtil;
import com.yusof.ai_backend.dto.*;
import com.yusof.ai_backend.model.User;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final AuthService service;
    private final JwtUtil jwt;

    public AuthController(AuthService service, JwtUtil jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest req) {
        return service.register(req.getEmail(), req.getPassword());
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {

        User u = service.login(req.getEmail(), req.getPassword());

        return jwt.generateToken(u.getId().toString());
    }
}
