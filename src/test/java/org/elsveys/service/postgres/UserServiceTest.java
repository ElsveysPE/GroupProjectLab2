package org.elsveys.service.postgres;

import org.elsveys.entity.User;
import org.elsveys.enums.UserRole;
import org.elsveys.repository.jpa.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setUserRole(UserRole.USER);
        testUser.setSpecialization("Developer");
        testUser.setDeleted(false);
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        User user2 = new User();
        user2.setId(2);
        user2.setUsername("user2");
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUser_WhenExists_ShouldReturnUser() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));

        User result = userService.getUser(1);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void getUser_WhenNotExists_ShouldThrowException() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.getUser(99));
    }

    @Test
    void createUser_ShouldSaveAndReturnUser() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.createUser(testUser);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUser_ShouldSaveAndReturnUser() {
        testUser.setUsername("updatedname");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.updateUser(testUser);

        assertNotNull(result);
        assertEquals("updatedname", result.getUsername());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void getUserByAlias_ShouldReturnUser() {
        when(userRepository.findByCredentialsAlias("testalias")).thenReturn(Optional.of(testUser));

        User result = userService.getUserByAlias("testalias");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void getUserByAlias_WhenNotExists_ShouldThrowException() {
        when(userRepository.findByCredentialsAlias("unknown")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.getUserByAlias("unknown"));
    }
}
