package com.project.project.repository;

import com.project.project.entity.ClassTeacher;
import com.project.project.entity.SchoolClass;
import com.project.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassTeacherRepository extends JpaRepository<ClassTeacher, Long> {





    List<ClassTeacher> findByTeacherAndActiveTrue(User teacher);

    Optional<ClassTeacher> findByTeacherAndSchoolClassAndActiveTrue(
            User teacher,
            SchoolClass schoolClass
    );

    Optional<ClassTeacher> findByTeacherAndSchoolClass(
            User teacher,
            SchoolClass schoolClass
    );

    List<ClassTeacher> findBySchoolClassAndActiveTrue(SchoolClass schoolClass);


//    Optional<ClassTeacher> findBySchoolClassAndTeacher(
//            SchoolClass schoolClass,
//            User teacher
//    );
//
//    List<ClassTeacher> findByTeacher(User teacher);


}
