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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentResultControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired McqQuestionRepository mcqQuestionRepository;
    @Autowired McqAnswerRepository mcqAnswerRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;
    User teacher;

    @BeforeEach
    void setup() {
        cleaner.clear();

        // ✅ Create STUDENT
        User student = new User();
        student.setName("Alice");
        student.setEmail("s@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);

        token = jwtUtil.generateToken("s@mail.com");

        // ✅ Create TEACHER (needed for createdBy)
        teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        // ✅ Create CLASS
        SchoolClass cls = new SchoolClass();
        cls.setName("10th");
        cls.setActive(true);
        classRepository.save(cls);

        // ✅ Assign student to class
        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(cls);
        sc.setActive(true);
        studentClassRepository.save(sc);

        // ✅ Create ASSIGNMENT (🔥 FIX HERE)
        Assignment a = new Assignment();
        a.setTitle("MCQ Test");
        a.setType(AssignmentType.MCQ);
        a.setActive(true);
        a.setSchoolClass(cls);
        a.setCreatedBy(teacher); // 🔥 REQUIRED
        assignmentRepository.save(a);

        assignmentId = a.getId();

        // ✅ MCQ Question
        McqQuestion q1 = new McqQuestion();
        q1.setAssignment(a);
        q1.setQuestion("2+2?");
        q1.setMarks(5);
        q1.setCorrectOption("A");
        q1.setOptionA("A");
        q1.setOptionB("B");
        q1.setOptionC("C");
        q1.setOptionD("D");
        mcqQuestionRepository.save(q1);

        // ✅ Student submission
        McqAnswer ans = new McqAnswer();
        ans.setQuestion(q1);
        ans.setStudent(student);
        ans.setSelectedOption("A");
        ans.setCorrect(true);
        ans.setMarksObtained(5);
        mcqAnswerRepository.save(ans);
    }

    @Test
    void studentCanViewResult() throws Exception {

        mockMvc.perform(get("/api/student/results/" + assignmentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignmentId").value(assignmentId))
                .andExpect(jsonPath("$.totalMarks").value(5))
                .andExpect(jsonPath("$.obtainedMarks").value(5));
    }
}
