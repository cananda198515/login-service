package com.example.loginservice.service;

import com.example.loginservice.model.User;
import com.example.loginservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private LoginService loginService;

    @Test
    void authenticate_returnsTrue_whenUserExistsAndPasswordMatches() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(new User("alice", "hash")));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);

        assertTrue(loginService.authenticate("alice", "secret"));
    }

    @Test
    void authenticate_returnsFalse_whenPasswordDoesNotMatch() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(new User("alice", "hash")));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertFalse(loginService.authenticate("alice", "wrong"));
    }

    @Test
    void authenticate_returnsFalse_whenUserNotFound() {
        when(userRepository.findByUsername("bob")).thenReturn(Optional.empty());

        assertFalse(loginService.authenticate("bob", "secret"));
    }

    @Test
    void authenticate_returnsFalse_whenInputMissing() {
        assertFalse(loginService.authenticate(null, "secret"));
        assertFalse(loginService.authenticate("alice", null));
        assertFalse(loginService.authenticate(" ", "secret"));
        assertFalse(loginService.authenticate("alice", ""));
        verifyNoInteractions(userRepository, passwordEncoder);
    }
}
