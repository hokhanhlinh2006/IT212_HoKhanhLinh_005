package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "learning_path_enrollments",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "learning_path_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPathEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "learning_path_id", nullable = false)
    private LearningPath learningPath;

    @Column(name = "enrolled_at")
    private LocalDateTime enrolledAt;
}
