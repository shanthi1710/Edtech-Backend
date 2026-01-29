package com.project.project.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Table(name = "classes")
public class SchoolClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "schoolClass", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ClassTeacher> teachers;

    @OneToMany(mappedBy = "schoolClass", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<StudentClass> students;

    @OneToMany(mappedBy = "schoolClass", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Assignment> assignments;

}
