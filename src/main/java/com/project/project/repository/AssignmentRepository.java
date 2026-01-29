package com.project.project.repository;

import com.project.project.entity.Assignment;
import com.project.project.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findBySchoolClassAndActiveTrue(SchoolClass schoolClass);

    boolean existsByTitleIgnoreCaseAndSchoolClassAndActiveTrue(
            String title,
            SchoolClass schoolClass
    );
}
