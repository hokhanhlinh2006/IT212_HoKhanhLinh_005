package com.elearning.models.repositories;

import com.elearning.models.entities.LearningPathEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LearningPathEnrollmentRepository extends JpaRepository<LearningPathEnrollment, Long> {
    Optional<LearningPathEnrollment> findByUserIdAndLearningPathId(Long userId, Long learningPathId);
    
    boolean existsByUserIdAndLearningPathId(Long userId, Long learningPathId);
}
