package com.project.project.repository;

import com.project.project.entity.StudentClass;
import com.project.project.entity.SchoolClass;
import com.project.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentClassRepository extends JpaRepository<StudentClass, Long> {

    Optional<StudentClass> findByStudent(User student);

    List<StudentClass> findBySchoolClass(SchoolClass schoolClass);

    List<StudentClass> findBySchoolClassAndActiveTrue(SchoolClass schoolClass);

    List<StudentClass> findByActiveTrue();

    Optional<StudentClass> findByStudentAndActiveTrue(User student);

    Optional<StudentClass> findByStudentAndSchoolClassAndActiveTrue(
            User student,
            SchoolClass schoolClass
    );


}

