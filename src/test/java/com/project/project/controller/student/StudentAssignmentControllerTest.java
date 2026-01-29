package com.project.project.controller.student;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.*;
import com.project.project.repository.*;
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
class StudentAssignmentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired TextQuestionRepository textQuestionRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;
    Long questionId;

    @BeforeEach
    void setup() {
        cleaner.clear();

        // ✅ Student
        User student = new User();
        student.setName("Alice");
        student.setEmail("s@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);

        token = jwtUtil.generateToken("s@mail.com");

        // ✅ Teacher (REQUIRED for createdBy)
        User teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        // ✅ Class
        SchoolClass cls = new SchoolClass();
        cls.setName("10th");
        cls.setActive(true);
        classRepository.save(cls);

        // ✅ Student-Class mapping
        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(cls);
        sc.setActive(true);
        studentClassRepository.save(sc);

        // ✅ Assignment (🔥 FIX HERE)
        Assignment a = new Assignment();
        a.setTitle("Text Assignment");
        a.setType(AssignmentType.TEXT);
        a.setActive(true);
        a.setSchoolClass(cls);
        a.setCreatedBy(teacher); // 🔥 REQUIRED
        assignmentRepository.save(a);

        assignmentId = a.getId();

        // ✅ Question
        TextQuestion q = new TextQuestion();
        q.setAssignment(a);
        q.setQuestion("Explain Java");
        q.setMarks(5);
        textQuestionRepository.save(q);

        questionId = q.getId();
    }

    @Test
    void studentCanViewAssignment() throws Exception {

        mockMvc.perform(get("/api/student/assignments/" + assignmentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Text Assignment"))
                .andExpect(jsonPath("$.questions[0].question").value("Explain Java"));
    }

    @Test
    void studentCanSubmitTextAssignment() throws Exception {

        String json = """
        {
          "assignmentId": %d,
          "answers": [
            { "questionId": %d, "answer": "Java is OOP" }
          ]
        }
        """.formatted(assignmentId, questionId);

        mockMvc.perform(post("/api/student/assignments/submit-text")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Text assignment submitted successfully"));
    }
}
