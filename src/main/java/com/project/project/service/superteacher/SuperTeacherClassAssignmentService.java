package com.project.project.service.superteacher;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.TeacherResponse;
import com.project.project.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SuperTeacherClassAssignmentService {

    private final SchoolClassRepository classRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final SchoolClassRepository schoolClassRepository;

    // ASSIGN TEACHER TO CLASS
    public void assignTeacherToClass(Long classId, Long teacherId) {

        User teacher = getActiveTeacher(teacherId);

        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Optional<ClassTeacher> existing =
                classTeacherRepository.findByTeacherAndSchoolClass(teacher, schoolClass);

        if (existing.isPresent()) {

            ClassTeacher ct = existing.get();

            if (ct.isActive()) {
                throw new BusinessException("Teacher already assigned to this class");
            }

            ct.setActive(true);
            classTeacherRepository.save(ct);
            return;
        }

        ClassTeacher mapping = new ClassTeacher();
        mapping.setTeacher(teacher);
        mapping.setSchoolClass(schoolClass);
        mapping.setActive(true);

        classTeacherRepository.save(mapping);
    }

    // VIEW TEACHERS OF A CLASS
    public List<TeacherResponse> getTeachersOfClass(Long classId) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        return classTeacherRepository
                .findBySchoolClassAndActiveTrue(schoolClass)
                .stream()
                .map(ct -> {
                    User teacher = getActiveTeacher(ct.getTeacher().getId());

                    return new TeacherResponse(
                            teacher.getId(),
                            teacher.getName(),
                            teacher.getEmail()
                    );
                })
                .toList();
    }

    private User getActiveTeacher(Long teacherId) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("User is not a teacher");
        }

        if (!teacher.isEnabled()) {
            throw new BusinessException("Teacher account is deactivated");
        }

        return teacher;
    }
}
