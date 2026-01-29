package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.StudentResponse;
import com.project.project.io.SuperTeacherUpdateTeacherRequest;
import com.project.project.io.TeacherDetailsResponse;
import com.project.project.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherService {

    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentClassRepository studentClassRepository;

    private TeacherDetailsResponse buildTeacherResponse(User teacher) {

        List<String> classNames = classTeacherRepository
                .findByTeacherAndActiveTrue(teacher)
                .stream()
                .map(ct -> ct.getSchoolClass().getName())
                .toList();

        return new TeacherDetailsResponse(
                teacher.getId(),
                teacher.getName(),
                teacher.getEmail(),
                teacher.isEnabled(),
                classNames.isEmpty() ? List.of("Not assigned") : classNames
        );
    }

    public TeacherDetailsResponse getTeacherByEmail(String email) {

        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER)
            throw new BusinessException("Not a teacher");

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher account is deactivated");

        return buildTeacherResponse(teacher);
    }

    public TeacherDetailsResponse getTeacher(Long teacherId) {
        User teacher = getActiveTeacher(teacherId);
        return buildTeacherResponse(teacher);
    }

    // Update teacher
    public void updateTeacher(Long teacherId, SuperTeacherUpdateTeacherRequest req) {

        User teacher = getActiveTeacher(teacherId);

        if (req.getName() != null)
            teacher.setName(req.getName());

        if (req.getEmail() != null)
            teacher.setEmail(req.getEmail());

        userRepository.save(teacher);

        if (req.getClassId() != null) {

            SchoolClass schoolClass = schoolClassRepository.findById(req.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

            ClassTeacher ct = classTeacherRepository
                    .findByTeacherAndSchoolClass(teacher, schoolClass)
                    .orElseGet(() -> {
                        ClassTeacher newCt = new ClassTeacher();
                        newCt.setTeacher(teacher);
                        newCt.setSchoolClass(schoolClass);
                        return newCt;
                    });

            ct.setActive(true);
            classTeacherRepository.save(ct);
        }
    }

    // Unassign teacher from class
    public void unassignTeacherFromClass(Long teacherId, Long classId) {

        User teacher = getActiveTeacher(teacherId);

        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        ClassTeacher mapping = classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new BusinessException("Teacher not assigned to this class"));

        mapping.setActive(false);
        classTeacherRepository.save(mapping);
    }

    // Deactivate teacher
    public void removeTeacher(Long teacherId) {
        User teacher = getActiveTeacher(teacherId);
        teacher.setEnabled(false);
        userRepository.save(teacher);
    }

    // Restore teacher
    public void restoreTeacher(Long teacherId) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.isEnabled()) {
            throw new BusinessException("Teacher already active");
        }

        teacher.setEnabled(true);
        userRepository.save(teacher);
    }

    // View students of my class
    public List<StudentResponse> getStudentsOfMyClass(
            Long classId,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is inactive");

        if (teacher.getRole() != Role.TEACHER)
            throw new BusinessException("Not a teacher");

        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        if (!schoolClass.isActive())
            throw new InactiveAccountException("Class is inactive");

        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new BusinessException("You are not assigned to this class"));

        return studentClassRepository
                .findBySchoolClassAndActiveTrue(schoolClass)
                .stream()
                .filter(sc -> sc.getStudent().isEnabled())
                .map(sc -> new StudentResponse(
                        sc.getStudent().getId(),
                        sc.getStudent().getName(),
                        sc.getStudent().getEmail()
                ))
                .toList();
    }

    private User getActiveTeacher(Long id) {

        User teacher = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER)
            throw new BusinessException("Not a teacher");

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is deactivated");

        return teacher;
    }
}
