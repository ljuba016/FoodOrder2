package com.example.foodorder.service;

import com.example.foodorder.model.Role;
import com.example.foodorder.model.User;
import com.example.foodorder.repository.RoleRepository;
import com.example.foodorder.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser() {

        Role role = new Role(1L, "ROLE_USER");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("pass")).thenReturn("encoded");


        User user = new User("Test", "test@email.com", "encoded", role);
        when(userRepository.save(any(User.class))).thenReturn(user);


        User result = userService.registerUser("Test", "test@email.com", "pass");


        assertEquals("Test", result.getFullName());
        assertEquals("encoded", result.getPassword());
        assertEquals("ROLE_USER", result.getRole().getName());
    }
}
