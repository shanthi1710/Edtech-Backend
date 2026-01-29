package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.AssignmentResponse;
import com.project.project.io.CreateAssignmentRequest;
import com.project.project.io.StudentResponse;
import com.project.project.io.UpdateAssignmentRequest;
import com.project.project.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SchoolClassRepository classRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final StudentClassRepository studentClassRepository;
    private final McqAnswerRepository mcqAnswerRepository;
    private final TextAnswerRepository textAnswerRepository;

    // CREATE ASSIGNMENT (SECURE)
    public void createAssignment(CreateAssignmentRequest request, String teacherEmail) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new AccessViolationException("Only teachers can create assignments");
        }

        if (!teacher.isEnabled()) {
            throw new InactiveAccountException("Teacher account is deactivated");
        }

        SchoolClass schoolClass = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        if (!schoolClass.isActive()) {
            throw new BusinessException("Class is not active");
        }

        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));


        boolean exists = assignmentRepository
                .existsByTitleIgnoreCaseAndSchoolClassAndActiveTrue(
                        request.getTitle(),
                        schoolClass
                );

        if (exists) {
            throw new BusinessException(
                    "Assignment with same title already exists in this class"
            );
        }

        Assignment assignment = new Assignment();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setType(request.getType());
        assignment.setDueDate(request.getDueDate());
        assignment.setSchoolClass(schoolClass);
        assignment.setCreatedBy(teacher);
        assignment.setActive(true);

        assignmentRepository.save(assignment);
    }



    public List<AssignmentResponse> getAssignmentsByClass(
            Long classId,
            String teacherEmail
    ) {


        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));


        if (teacher.getRole() != Role.TEACHER) {
            throw new AccessViolationException("Only teachers can view assignments");
        }


        if (!teacher.isEnabled()) {
            throw new InactiveAccountException("Teacher account is deactivated");
        }


        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));


        if (!schoolClass.isActive()) {
            throw new BusinessException("Class is not active");
        }


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));


        return assignmentRepository
                .findBySchoolClassAndActiveTrue(schoolClass)
                .stream()
                .map(a -> new AssignmentResponse(
                        a.getId(),
                        a.getTitle(),
                        a.getType(),
                        a.getDueDate()
                ))
                .toList();
    }


    public void removeAssignment(Long assignmentId, String teacherEmail) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is disabled");


        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.isActive())
            throw new BusinessException("Assignment already removed");

        SchoolClass schoolClass = assignment.getSchoolClass();


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Not your class"));


        assignment.setActive(false);
        assignmentRepository.save(assignment);
    }


    public void restoreAssignment(Long assignmentId, String teacherEmail) {


        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher account disabled");


        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (assignment.isActive())
            throw new BusinessException("Assignment is already active");

        SchoolClass schoolClass = assignment.getSchoolClass();


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Not your class"));


        assignment.setActive(true);
        assignmentRepository.save(assignment);
    }

    public List<StudentResponse> getNotSubmittedStudents(
            Long assignmentId,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher disabled");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.isActive())
            throw new BusinessException("Assignment is inactive");

        SchoolClass schoolClass = assignment.getSchoolClass();

        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException("Not your class"));

        // All students of class
        List<StudentClass> students =
                studentClassRepository.findBySchoolClassAndActiveTrue(schoolClass);

        // Submitted MCQ
        List<Long> mcqSubmittedStudents =
                mcqAnswerRepository.findByQuestion_Assignment_Id(assignmentId)
                        .stream()
                        .map(a -> a.getStudent().getId())
                        .distinct()
                        .toList();

        // Submitted TEXT
        List<Long> textSubmittedStudents =
                textAnswerRepository.findByQuestion_Assignment_Id(assignmentId)
                        .stream()
                        .map(a -> a.getStudent().getId())
                        .distinct()
                        .toList();

        return students.stream()
                .map(StudentClass::getStudent)
                .filter(student ->
                        !mcqSubmittedStudents.contains(student.getId()) &&
                                !textSubmittedStudents.contains(student.getId())
                )
                .map(student -> new StudentResponse(
                        student.getId(),
                        student.getName(),
                        student.getEmail()
                ))
                .toList();
    }

    public void updateAssignment(
            Long assignmentId,
            UpdateAssignmentRequest request,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new RuntimeException("Teacher is inactive");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.isActive())
            throw new RuntimeException("Assignment is deleted");

        SchoolClass schoolClass = assignment.getSchoolClass();

        if (!schoolClass.isActive())
            throw new RuntimeException("Class is inactive");

        // Ownership check
        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new RuntimeException(
                        "You do not own this assignment"
                ));

        if (request.getTitle() != null)
            assignment.setTitle(request.getTitle());

        if (request.getDescription() != null)
            assignment.setDescription(request.getDescription());

        if (request.getDueDate() != null)
            assignment.setDueDate(request.getDueDate());

        assignmentRepository.save(assignment);
    }

}
