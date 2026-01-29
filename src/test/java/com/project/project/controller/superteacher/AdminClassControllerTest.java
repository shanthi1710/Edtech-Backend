package com.project.project.controller.superteacher;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.Role;
import com.project.project.entity.SchoolClass;
import com.project.project.entity.User;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminClassControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    SchoolClassRepository classRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    TestDatabaseCleaner cleaner;

    private String superTeacherToken;

    @BeforeEach
    void setup() {

        cleaner.clear();
        User superTeacher = new User();
        superTeacher.setName("Admin");
        superTeacher.setEmail("admin@mail.com");
        superTeacher.setPassword(passwordEncoder.encode("1234"));
        superTeacher.setRole(Role.SUPER_TEACHER);
        userRepository.save(superTeacher);

        superTeacherToken = jwtUtil.generateToken("admin@mail.com");
    }

    @Test
    void superTeacherCanCreateClass() throws Exception {

        mockMvc.perform(post("/api/super-teacher/classes")
                        .header("Authorization", "Bearer " + superTeacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name":"Java",
                              "description":"Java Batch"
                            }
                        """))
                .andExpect(status().isOk());

        assert classRepository.findByName("Java").isPresent();
    }

    @Test
    void superTeacherCanViewClasses() throws Exception {

        SchoolClass c = new SchoolClass();
        c.setName("Spring");
        c.setDescription("Spring Boot");
        classRepository.save(c);

        mockMvc.perform(get("/api/super-teacher/classes")
                        .header("Authorization", "Bearer " + superTeacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Spring"));
    }

    @Test
    void superTeacherCanUpdateClass() throws Exception {

        SchoolClass c = new SchoolClass();
        c.setName("Old");
        c.setDescription("Old desc");
        classRepository.save(c);

        mockMvc.perform(put("/api/super-teacher/classes/" + c.getId())
                        .header("Authorization", "Bearer " + superTeacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name":"New Name",
                              "description":"Updated"
                            }
                        """))
                .andExpect(status().isOk());

        SchoolClass updated = classRepository.findById(c.getId()).get();
        assert updated.getName().equals("New Name");
    }

    @Test
    void studentCannotAccessSuperTeacherApis() throws Exception {

        User student = new User();
        student.setName("Student");
        student.setEmail("s@mail.com");
        student.setPassword(passwordEncoder.encode("1234"));
        student.setRole(Role.STUDENT);
        userRepository.save(student);

        String studentToken = jwtUtil.generateToken("s@mail.com");

        mockMvc.perform(get("/api/super-teacher/classes")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }
}

