package org.elsveys.service.auth;

import org.elsveys.entity.Credentials;
import org.elsveys.entity.User;
import org.elsveys.enums.UserRole;
import org.elsveys.repository.jpa.CredentialsRepository;
import org.elsveys.repository.jpa.UserRepository;
import org.elsveys.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CredentialsRepository credentialsRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Credentials testCredentials;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setUserRole(UserRole.USER);
        testUser.setSpecialization("Developer");
        testUser.setDeleted(false);

        testCredentials = new Credentials();
        testCredentials.setId(1);
        testCredentials.setAlias("testalias");
        testCredentials.setPassword("hashedpassword");
        testCredentials.setUser(testUser);
        testCredentials.setDeleted(false);
    }

    @Test
    void login_WithValidCredentials_ShouldReturnToken() {
        when(credentialsRepository.findByAlias("testalias")).thenReturn(Optional.of(testCredentials));
        when(passwordEncoder.matches("password", "hashedpassword")).thenReturn(true);
        when(jwtUtil.generateToken("testalias", "USER")).thenReturn("jwt-token");

        String result = authService.login("testalias", "password");

        assertEquals("jwt-token", result);
    }

    @Test
    void login_WithInvalidAlias_ShouldThrowException() {
        when(credentialsRepository.findByAlias("unknown")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.login("unknown", "password"));
    }

    @Test
    void login_WithInvalidPassword_ShouldThrowException() {
        when(credentialsRepository.findByAlias("testalias")).thenReturn(Optional.of(testCredentials));
        when(passwordEncoder.matches("wrongpassword", "hashedpassword")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.login("testalias", "wrongpassword"));
    }

    @Test
    void login_WithDeletedUser_ShouldThrowException() {
        testUser.setDeleted(true);
        when(credentialsRepository.findByAlias("testalias")).thenReturn(Optional.of(testCredentials));
        when(passwordEncoder.matches("password", "hashedpassword")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> authService.login("testalias", "password"));
    }

    @Test
    void register_WithNewAlias_ShouldCreateUser() {
        when(credentialsRepository.findByAlias("newalias")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(passwordEncoder.encode("password")).thenReturn("hashedpassword");
        when(credentialsRepository.save(any(Credentials.class))).thenReturn(testCredentials);

        assertDoesNotThrow(() -> authService.register(
                "newuser", "new@email.com", "newalias", "password", "Tester"
        ));

        verify(userRepository, times(1)).save(any(User.class));
        verify(credentialsRepository, times(1)).save(any(Credentials.class));
    }

    @Test
    void register_WithExistingAlias_ShouldThrowException() {
        when(credentialsRepository.findByAlias("testalias")).thenReturn(Optional.of(testCredentials));

        assertThrows(RuntimeException.class, () -> authService.register(
                "newuser", "new@email.com", "testalias", "password", "Tester"
        ));
    }
}
