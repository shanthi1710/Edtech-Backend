package com.project.project.controller.student;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.UserRepository;
import com.project.project.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;

    @BeforeEach
    void setup() {
        cleaner.clear();

        User student = new User();
        student.setName("Alice");
        student.setEmail("s@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);

        token = jwtUtil.generateToken("s@mail.com");
    }


    @Test
    void studentCanViewProfile() throws Exception {
        mockMvc.perform(get("/api/student/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("s@mail.com"))
                .andExpect(jsonPath("$.name").value("Alice"));
    }


    @Test
    void studentCanUpdateProfile() throws Exception {

        String json = """
        {
          "name": "Alice Updated"
        }
        """;

        mockMvc.perform(put("/api/student/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Profile updated"));

        // verify in DB
        User updated = userRepository.findByEmail("s@mail.com").orElseThrow();
        assert updated.getName().equals("Alice Updated");
    }
}
