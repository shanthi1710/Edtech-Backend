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
class TeacherEvaluationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired TextQuestionRepository textQuestionRepository;
    @Autowired TextAnswerRepository textAnswerRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired
    TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;
    Long studentId;
    Long textAnswerId;

    @BeforeEach
    void setup() {

        cleaner.clear();

        // 👨‍🏫 Teacher
        User teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("teacher@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("teacher@mail.com");

        // 👩‍🎓 Student
        User student = new User();
        student.setName("Alice");
        student.setEmail("student@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);
        studentId = student.getId();

        // 🏫 Class
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName("10th");
        schoolClass.setActive(true);
        classRepository.save(schoolClass);

        // 👨‍🏫 Assign teacher
        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(schoolClass);
        ct.setActive(true);
        classTeacherRepository.save(ct);

        // 👩‍🎓 Assign student
        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(schoolClass);
        sc.setActive(true);
        studentClassRepository.save(sc);

        // 📘 Assignment
        Assignment assignment = new Assignment();
        assignment.setTitle("Essay");
        assignment.setType(AssignmentType.TEXT);
        assignment.setSchoolClass(schoolClass);
        assignment.setCreatedBy(teacher);
        assignment.setActive(true);
        assignmentRepository.save(assignment);
        assignmentId = assignment.getId();

        // ❓ Text Question
        TextQuestion question = new TextQuestion();
        question.setQuestion("What is Java?");
        question.setMarks(10);
        question.setAssignment(assignment);
        textQuestionRepository.save(question);

        // 📝 Student Answer
        TextAnswer answer = new TextAnswer();
        answer.setQuestion(question);
        answer.setStudent(student);
        answer.setAnswer("Java is a programming language");
        answer.setEvaluated(false);
        textAnswerRepository.save(answer);
        textAnswerId = answer.getId();
    }

    @Test
    void teacherCanViewStudentTextSubmissions() throws Exception {

        mockMvc.perform(get("/api/teacher/evaluation/text/assignment/" + assignmentId +
                        "/student/" + studentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Alice"))
                .andExpect(jsonPath("$[0].answer").value("Java is a programming language"))
                .andExpect(jsonPath("$[0].evaluated").value(false));
    }

    @Test
    void teacherCanEvaluateTextAnswers() throws Exception {

        String json = """
                {
                  "evaluations": [
                    {
                      "textAnswerId": %d,
                      "marksObtained": 8
                    }
                  ]
                }
                """.formatted(textAnswerId);

        mockMvc.perform(post("/api/teacher/evaluation/text/student")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Student text answers evaluated successfully"));

        // 🔎 Verify updated
        TextAnswer updated = textAnswerRepository.findById(textAnswerId).get();
        assert updated.getMarksObtained() == 8;
        assert updated.isEvaluated();
    }
}

