package com.project.project.controller.superteacher;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.*;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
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
class AdminStudentAssignClassControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    SchoolClassRepository classRepository;

    @Autowired
    StudentClassRepository studentClassRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    TestDatabaseCleaner cleaner;

    private String superTeacherToken;
    private Long classId;
    private Long studentId;

    @BeforeEach
    void setup() {
        cleaner.clear();

        // SUPER TEACHER
        User admin = new User();
        admin.setName("Admin");                    // 🔥 REQUIRED
        admin.setEmail("admin@mail.com");
        admin.setPassword(passwordEncoder.encode("1234"));
        admin.setRole(Role.SUPER_TEACHER);
        admin.setEnabled(true);                   // 🔥 Good practice
        userRepository.save(admin);

        superTeacherToken = jwtUtil.generateToken("admin@mail.com");

        // CLASS
        SchoolClass cls = new SchoolClass();
        cls.setName("Java");
        cls.setDescription("Java Batch");
        cls.setActive(true);
        classRepository.save(cls);
        classId = cls.getId();

        // STUDENT
        User student = new User();
        student.setName("Student One");           // 🔥 REQUIRED
        student.setEmail("s@mail.com");
        student.setPassword(passwordEncoder.encode("1234"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);
        studentId = student.getId();
    }


    @Test
    void superTeacherCanAssignStudentToClass() throws Exception {

        mockMvc.perform(post("/api/super-teacher/class-students")
                        .header("Authorization", "Bearer " + superTeacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "classId": %d,
                          "studentId": %d
                        }
                        """.formatted(classId, studentId)))
                .andExpect(status().isOk());

        assert studentClassRepository.findByStudent(
                userRepository.findById(studentId).get()
        ).isPresent();
    }

    @Test
    void superTeacherCanViewStudentsOfClass() throws Exception {

        // manually assign
        StudentClass sc = new StudentClass();
        sc.setStudent(userRepository.findById(studentId).get());
        sc.setSchoolClass(classRepository.findById(classId).get());
        sc.setActive(true);
        studentClassRepository.save(sc);

        mockMvc.perform(get("/api/super-teacher/class-students/" + classId)
                        .header("Authorization", "Bearer " + superTeacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("s@mail.com"));
    }
}
