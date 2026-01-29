package com.project.project.controller;
import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    TestDatabaseCleaner cleaner;

    @BeforeEach
    void setup() {
        cleaner.clear();
    }


    @Test
    void shouldRegisterStudent() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                      {
                        "name":"John",
                        "email":"john@mail.com",
                        "password":"123456"
                      }
                    """))
                .andExpect(status().isOk());
    }
    @Test
    void shouldLoginAndReturnJwt() throws Exception {
        User user = new User();
        user.setName("John");
        user.setEmail("john@mail.com");
        user.setPassword(encoder.encode("123456")); // MUST match request
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        userRepository.save(user);

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                      {
                        "email":"john@mail.com",
                        "password":"123456"
                      }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

}
