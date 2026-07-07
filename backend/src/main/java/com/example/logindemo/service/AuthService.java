package com.example.logindemo.service;

import com.example.logindemo.dto.LoginRequest;
import com.example.logindemo.dto.LoginResponse;
import com.example.logindemo.entity.User;
import com.example.logindemo.repository.UserRepository;
import com.example.logindemo.util.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername()).orElse(null);

        // 统一执行密码验证，避免时间差异暴露用户存在性
        boolean isValid = false;
        if (user != null) {
            isValid = passwordEncoder.matches(request.getPassword(), user.getPassword());
        } else {
            // 执行假验证，耗时与真实验证接近
            passwordEncoder.matches(request.getPassword(), "$2a$10$dummyHashToPreventTimingAttack1234567890123456789012");
        }

        if (!isValid) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        long expiresIn = jwtUtil.getExpiration();

        return new LoginResponse(token, expiresIn, user.getUsername());
    }
}
