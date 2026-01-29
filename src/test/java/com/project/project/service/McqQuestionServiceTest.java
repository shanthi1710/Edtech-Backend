package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.io.CreateMcqQuestionRequest;
import com.project.project.repository.*;
import com.project.project.service.teacher.McqQuestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class McqQuestionServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock McqQuestionRepository mcqRepository;
    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;

    @InjectMocks
    McqQuestionService service;

    @Test
    void shouldAddMcqQuestions() {

        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setId(10L);
        assignment.setActive(true);
        assignment.setType(AssignmentType.MCQ);
        assignment.setSchoolClass(cls);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        when(assignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));

        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.of(new ClassTeacher()));

        CreateMcqQuestionRequest.McqItem item = new CreateMcqQuestionRequest.McqItem();
        item.setQuestion("2+2?");
        item.setOptionA("1");
        item.setOptionB("4");
        item.setOptionC("3");
        item.setOptionD("5");
        item.setCorrectOption("B");
        item.setMarks(1);

        CreateMcqQuestionRequest req = new CreateMcqQuestionRequest();
        req.setAssignmentId(10L);
        req.setQuestions(List.of(item));

        service.addMcqQuestion(req, "t@mail.com");

        verify(mcqRepository).save(any(McqQuestion.class));
    }

    @Test
    void shouldRejectNonMcqAssignment() {

        User teacher = new User();
        teacher.setId(1L);
        teacher.setEmail("t@mail.com");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        cls.setId(2L);
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setId(10L);
        assignment.setType(AssignmentType.TEXT); // ❌ Not MCQ
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        when(assignmentRepository.findById(10L))
                .thenReturn(Optional.of(assignment));



        CreateMcqQuestionRequest req = new CreateMcqQuestionRequest();
        req.setAssignmentId(10L);
        req.setQuestions(List.of(new CreateMcqQuestionRequest.McqItem()));

        assertThrows(IllegalArgumentException.class, () ->
                service.addMcqQuestion(req, "t@mail.com")
        );
    }
}
