package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.EvaluateTextAnswerRequest;
import com.project.project.io.EvaluateTextAnswersBulkRequest;
import com.project.project.io.TextSubmissionResponse;
import com.project.project.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherEvaluationService {

    private final TextAnswerRepository textAnswerRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final StudentClassRepository studentClassRepository;

    // VIEW STUDENT TEXT SUBMISSIONS
    public List<TextSubmissionResponse> getTextSubmissionsByStudent(
            Long assignmentId,
            Long studentId,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER)
            throw new AccessViolationException("Not a teacher");

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher account disabled");


        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.isActive())
            throw new BusinessException("Assignment inactive");

        SchoolClass schoolClass = assignment.getSchoolClass();


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Not your class"));


        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (!student.isEnabled())
            throw new InactiveAccountException("Student deactivated");

        studentClassRepository
                .findByStudentAndSchoolClassAndActiveTrue(student, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Student not in this class"));


        return textAnswerRepository
                .findByQuestion_Assignment_IdAndStudent_IdAndQuestion_Assignment_ActiveTrue(
                        assignmentId,
                        studentId
                )
                .stream()
                .map(a -> new TextSubmissionResponse(
                        a.getId(),
                        a.getStudent().getName(),
                        a.getQuestion().getQuestion(),
                        a.getAnswer(),
                        a.getMarksObtained(),
                        a.isEvaluated()
                ))
                .toList();
    }

    // BULK EVALUATION
    public void evaluateTextAnswersBulk(
            EvaluateTextAnswersBulkRequest request,
            String teacherEmail
    ) {
        for (EvaluateTextAnswersBulkRequest.TextEvaluationItem item
                : request.getEvaluations()) {

            TextAnswer answer = textAnswerRepository.findById(item.getTextAnswerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));

            Assignment assignment = answer.getQuestion().getAssignment();
            SchoolClass schoolClass = assignment.getSchoolClass();

            User teacher = userRepository.findByEmail(teacherEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

            classTeacherRepository
                    .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                    .orElseThrow(() -> new AccessViolationException(
                            "Not allowed to evaluate this assignment"
                    ));

            answer.setMarksObtained(item.getMarksObtained());
            answer.setEvaluated(true);
            textAnswerRepository.save(answer);
        }
    }
}
