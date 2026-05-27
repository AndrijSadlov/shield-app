package ua.viit.shield.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.User;
import ua.viit.shield.repository.UserRepository;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String DEMO_USERNAME = "demo";
    private static final String DEMO_PASSWORD = "demo123";
    private static final String DEMO_FULL_NAME = "Huryanov";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User user = userRepository.findByUsername(DEMO_USERNAME).orElse(null);
        String encoded = passwordEncoder.encode(DEMO_PASSWORD);
        if (user == null) {
            user = User.builder()
                    .username(DEMO_USERNAME)
                    .password(encoded)
                    .fullName(DEMO_FULL_NAME)
                    .build();
            userRepository.save(user);
            log.info("Demo user '{}' created", DEMO_USERNAME);
        } else if (!passwordEncoder.matches(DEMO_PASSWORD, user.getPassword())) {
            user.setPassword(encoded);
            userRepository.save(user);
            log.info("Demo user '{}' password reset to default", DEMO_USERNAME);
        }
    }
}
