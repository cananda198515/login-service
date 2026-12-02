package com.example.loginservice;

import com.example.loginservice.model.User;
import com.example.loginservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack test (controller -> service -> JPA repository -> DB).
 * Uses an in-memory H2 database (see src/test/resources/application.properties).
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("alice", passwordEncoder.encode("secret")));
    }

    @Test
    void login_returns200_forExistingUserWithCorrectPassword() throws Exception {
        perform("alice", "secret").andExpect(status().isOk());
    }

    @Test
    void login_returns403_forWrongPassword() throws Exception {
        perform("alice", "wrong").andExpect(status().isForbidden());
    }

    @Test
    void login_returns403_forUnknownUser() throws Exception {
        perform("nobody", "secret").andExpect(status().isForbidden());
    }

    @Test
    void login_returns403_forMissingFields() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    private org.springframework.test.web.servlet.ResultActions perform(String username, String password)
            throws Exception {
        return mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"));
    }
}
