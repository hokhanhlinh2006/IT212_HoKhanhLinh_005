package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "learning_path_courses",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"learning_path_id", "course_id"}),
        @UniqueConstraint(columnNames = {"learning_path_id", "step_number"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPathCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "learning_path_id", nullable = false)
    private LearningPath learningPath;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;
}
