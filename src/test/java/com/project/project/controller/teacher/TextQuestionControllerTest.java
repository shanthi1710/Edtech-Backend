package com.project.project.controller.teacher;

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
class TextQuestionControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired TextQuestionRepository textQuestionRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;

    @BeforeEach
    void setup() {
        cleaner.clear();

        User teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("t@mail.com");

        SchoolClass cls = new SchoolClass();
        cls.setName("10th");
        cls.setActive(true);
        classRepository.save(cls);

        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(cls);
        ct.setActive(true);
        classTeacherRepository.save(ct);

        Assignment assignment = new Assignment();
        assignment.setTitle("Text Test");
        assignment.setType(AssignmentType.TEXT);
        assignment.setSchoolClass(cls);
        assignment.setCreatedBy(teacher);
        assignment.setActive(true);
        assignmentRepository.save(assignment);

        assignmentId = assignment.getId();
    }

    @Test
    void teacherCanAddTextQuestions() throws Exception {
        String json = """
        {
          "assignmentId": %d,
          "questions": [
            { "question": "Explain Java", "marks": 5 }
          ]
        }
        """.formatted(assignmentId);

        mockMvc.perform(post("/api/teacher/text-questions")
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assert textQuestionRepository.count() == 1;
    }

    @Test
    void teacherCanViewTextQuestions() throws Exception {
        teacherCanAddTextQuestions();

        mockMvc.perform(get("/api/teacher/text-questions/assignment/" + assignmentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").value("Explain Java"))
                .andExpect(jsonPath("$[0].marks").value(5));
    }

    @Test
    void teacherCanUpdateTextQuestions() throws Exception {
        teacherCanAddTextQuestions();

        String json = """
        [
          { "question": "What is JVM?", "marks": 10 }
        ]
        """;

        mockMvc.perform(put("/api/teacher/text-questions/" + assignmentId)
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assert textQuestionRepository.findAll().get(0).getQuestion().equals("What is JVM?");
    }
}
