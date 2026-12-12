package com.szakdoga.backend.auth.services;
import com.szakdoga.backend.auth.controllers.UserController;
import com.szakdoga.backend.auth.dtos.*;
import com.szakdoga.backend.auth.model.*;
import com.szakdoga.backend.auth.repositories.*;
import com.szakdoga.backend.exceptions.InvalidCredentialsException;
import com.szakdoga.backend.exceptions.InvalidUsernameException;
import com.szakdoga.backend.exceptions.UserNotFoundException;
import io.jsonwebtoken.Claims;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final JwtService jwtService;
    private final QuizAttemptRepository quizAttemptRepository;
    public UserService(UserRepository userRepository, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, RoleRepository roleRepository, JwtService jwtService, QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.jwtService = jwtService;
        this.quizAttemptRepository = quizAttemptRepository;
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public User createUser(RegisterUserDto input) {
        User user = new User();
        user.setFirstName(input.getFirstName());
        user.setLastName(input.getLastName());

        // Encrypt password
        user.setPassword(passwordEncoder.encode(input.getPassword()));

        // Map roles and ensure bidirectional link
        List<RoleEntity> roleEntities = input.getRoles().stream()
                .map(roleName -> {
                    RoleEntity role = new RoleEntity();
                    role.setRoleName(roleName); // Assuming input.getRoles() is a List of Strings
                    role.setUser(user);         // Crucial: Set the "Many" side
                    return role;
                })
                .collect(Collectors.toList());

        user.setRoles(roleEntities);

        // No need to manually set createdAt due to @CreationTimestamp
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Transactional
    public User register(PlayerRegisterDTO playerRegisterDTO) {
        // 1. Validations
        if (!isValidUsername(playerRegisterDTO.getUsername())) {
            throw new InvalidUsernameException("Invalid username format.");
        }
        if (userRepository.existsByUsername(playerRegisterDTO.getUsername())) {
            throw new RuntimeException("Username already taken!");
        }

        // 2. Map User data
        User user = new User();
        user.setFirstName(playerRegisterDTO.getFirstName());
        user.setLastName(playerRegisterDTO.getLastName());
        user.setUsername(playerRegisterDTO.getUsername());
        user.setPassword(passwordEncoder.encode(playerRegisterDTO.getPassword()));
        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());


        User user1 = userRepository.save(user);
        // 3. Create and Link Role
        RoleEntity playerRole = new RoleEntity();
        playerRole.setRoleName("ROLE_PLAYER");
        playerRole.setUser(user1);
        roleRepository.save(playerRole);
        return user;
    }

    public User authenticate(LoginUserDto input) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            input.getUsername(),
                            input.getPassword()
                    )
            );

            return userRepository.findByUsername(input.getUsername())
                    .orElseThrow(() -> new UserNotFoundException("User with ID " + input.getUsername() + " not found."));
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException("Invalid ID or password.", e);
        }
    }
    public List<User> findAllUsers() {
        log.info("Fetching all users...");
        return userRepository.findAll();
    }

    public User findUserByName(String name) {
        log.info("Fetching user with ID: {}", name);
        return userRepository.findByUsername(name).orElseThrow(() -> new RuntimeException("User not found!"));
    }


    public User updateUser(User user) {
        if (!userRepository.existsByUsername(user.getUsername())) {
            return null;  // User not found
        }
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public boolean deleteUserById(int id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    public void changePassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username).orElseThrow(() ->
                new IllegalArgumentException("User not found"));

        // Encrypt and update the password
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
    public void changeUsername(String username, String newUsername) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Check if the username is already taken
        if (userRepository.existsByUsername(newUsername)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (!isValidUsername(newUsername)) {
            throw new IllegalArgumentException("Invalid username. It should not contain spaces, @, quotes, or special characters.");
        }
        user.setUsername(newUsername);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
    /**
     * Validates the username to ensure it does not contain prohibited characters.
     *
     * @param username The username to validate
     * @return true if the username is valid, false otherwise
     */
    private boolean isValidUsername(String username) {
        String regex = "^[a-zA-Z0-9._-]{3,30}$"; // Allow alphanumeric, ., _, -, length 3-30
        return username.matches(regex);
    }


    public UserShowDTO findUserShowByUsername(String username) {
        log.info("Fetching user with ID: {}", username);
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("User with ID " + username + " not found."));


        // Create the DTO with the filtered list of public emails and phone numbers

        return new UserShowDTO(user.getFirstName(), user.getLastName(), user.getUsername());
    }

    // AuthenticationService.java

    public LoginResponse refreshToken(String oldToken) {
        // Lejárt tokenből is kinyerjük a usernevet
        String userEmail = jwtService.extractUsernameFromExpiredToken(oldToken);

        var user = userRepository.findByUsername(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return createLoginResponse(user);
    }

    // AuthenticationService.java

    public LoginResponse createLoginResponse(User user) {
        String username = user.getUsername();
        String[] roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toArray(String[]::new);

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);

        String newToken = jwtService.generateToken(claims, username);

        // FONTOS: Mostani idő + a lejárati időtartam = Lejárat pontos időpontja
        long expirationTimestamp = System.currentTimeMillis() + jwtService.getTokenValidityInSeconds() * 1000;

        return LoginResponse.builder()
                .token(newToken)
                .expiresIn(expirationTimestamp) // Ezt küldjük a frontendnek
                .roles(roles)
                .build();
    }
    @Transactional
    public List<UserQuizHistoryDTO> getUserQuizHistory(String username) {
        log.info("Lekérdezés indítása: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Felhasználó nem található"));

        List<QuizAttempt> attempts = quizAttemptRepository.findAllByUserOrderByCompletedAtDesc(user);

        List<UserQuizHistoryDTO> result = attempts.stream()
                .filter(attempt -> attempt.getCompletedAt() != null)
                .map(attempt -> {
                    List<UserAnswerDTO> answers = attempt.getUserAnswers().stream()
                            .map(ua -> {
                                String uAns = "Nincs válasz";
                                String cAns = "Nincs megadva";

                                if (ua.getQuestion() != null) {
                                    // 1. FELHASZNÁLÓ VÁLASZÁNAK KINYERÉSE (Biztonságosan)
                                    if (ua.getSelectedChoices() != null && !ua.getSelectedChoices().isEmpty()) {
                                        if (ua.getQuestion().getQuestionType() == QuizQuestionType.SHORT_ANSWER) {
                                            uAns = ua.getSelectedChoices().stream()
                                                    .map(choice -> choice.getUserAnswer() != null ? choice.getUserAnswer().toString() : "")
                                                    .findFirst()
                                                    .orElse("Nincs válasz");
                                        } else {
                                            // Feleletválasztós összefűzése
                                            uAns = ua.getSelectedChoices().stream()
                                                    .filter(c -> c.getChoice() != null)
                                                    .map(c -> c.getChoice().getAnswer())
                                                    .collect(Collectors.joining(", "));
                                        }
                                    }

                                    // 2. HELYES VÁLASZ KINYERÉSE
                                    if (ua.getQuestion().getQuestionType() == QuizQuestionType.SHORT_ANSWER) {
                                        // Itt fordítva volt nálad a kód: a kérdésben tárolt helyes választ kell ide tenni
                                        cAns = ua.getAnswer();
                                    } else {
                                        cAns = ua.getQuestion().getChoices().stream()
                                                .filter(QuizChoices::isCorrect)
                                                .map(QuizChoices::getAnswer)
                                                .collect(Collectors.joining(", "));
                                    }
                                }

                                return new UserAnswerDTO(
                                        ua.getQuestion() != null ? ua.getQuestion().getQuestion() : "Törölt kérdés",
                                        uAns,
                                        cAns,
                                        ua.isCorrect()
                                );
                            }).collect(Collectors.toList());

                    return UserQuizHistoryDTO.builder()
                            .title(attempt.getQuiz() != null ? attempt.getQuiz().getTitle() : "Törölt kvíz")
                            .score(attempt.getTotalScore())
                            .totalQuestions(attempt.getQuiz() != null ? attempt.getQuiz().getQuizQuestions().size() : 0)
                            .completedAt(attempt.getCompletedAt())
                            .answers(answers)
                            .build();
                }).collect(Collectors.toList());

        log.info("Sikeres feldolgozás. Eredmények száma: {}", result.size());
        return result;
    }
}
