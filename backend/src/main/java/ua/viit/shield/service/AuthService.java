package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.dto.auth.LoginRequest;
import ua.viit.shield.dto.auth.LoginResponse;
import ua.viit.shield.dto.auth.RegisterRequest;
import ua.viit.shield.model.User;
import ua.viit.shield.repository.UserRepository;
import ua.viit.shield.security.JwtUtil;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public LoginResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Користувач з таким логіном вже існує");
        }
        User user = User.builder()
                .username(req.username())
                .password(passwordEncoder.encode(req.password()))
                .fullName(req.fullName() == null ? req.username() : req.fullName())
                .build();
        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getFullName());
    }

    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Невірні облікові дані"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Невірні облікові дані");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getFullName());
    }
}
