package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.TeacherAssignmentSubmissionsResponse;
import com.project.project.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherSubmissionService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final StudentClassRepository studentClassRepository;
    private final TextAnswerRepository textAnswerRepository;
    private final McqAnswerRepository mcqAnswerRepository;

    public List<TeacherAssignmentSubmissionsResponse> getAssignmentSubmissions(
            Long assignmentId,
            String teacherEmail
    ) {


        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is disabled");


        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.isActive())
            throw new BusinessException("Assignment is inactive");

        SchoolClass schoolClass = assignment.getSchoolClass();


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Not your class"));


        List<StudentClass> students =
                studentClassRepository.findBySchoolClassAndActiveTrue(schoolClass);


        return students.stream()
                .map(sc -> {
                    User student = sc.getStudent();

                    int textMarks = textAnswerRepository
                            .findByQuestion_AssignmentAndStudent(assignment, student)
                            .stream()
                            .mapToInt(a -> a.getMarksObtained() == null ? 0 : a.getMarksObtained())
                            .sum();

                    int mcqMarks = mcqAnswerRepository
                            .findByQuestion_AssignmentAndStudent(assignment, student)
                            .stream()
                            .mapToInt(McqAnswer::getMarksObtained)
                            .sum();

                    int totalMarks = textMarks + mcqMarks;
                    boolean submitted = totalMarks > 0;

                    return new TeacherAssignmentSubmissionsResponse(
                            student.getId(),
                            student.getName(),
                            totalMarks,
                            submitted
                    );
                })
                .filter(TeacherAssignmentSubmissionsResponse::getSubmitted)
                .toList();

    }
}
