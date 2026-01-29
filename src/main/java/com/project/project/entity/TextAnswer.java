package com.project.project.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Table(
        name = "text_answers",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"question_id", "student_id"})
        }
)
public class TextAnswer {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private TextQuestion question;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;


    @Column(columnDefinition = "TEXT")
    private String answer;

    private Integer marksObtained;

    private boolean evaluated = false;
}
