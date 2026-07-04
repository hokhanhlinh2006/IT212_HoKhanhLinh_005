package com.elearning.models.repositories;

import com.elearning.models.entities.LearningPathCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LearningPathCourseRepository extends JpaRepository<LearningPathCourse, Long> {
    Optional<LearningPathCourse> findByLearningPathIdAndCourseId(Long learningPathId, Long courseId);
    
    Optional<LearningPathCourse> findFirstByLearningPathIdAndStepNumberLessThanOrderByStepNumberDesc(Long learningPathId, Integer stepNumber);

    boolean existsByLearningPathIdAndStepNumber(Long learningPathId, Integer stepNumber);
}
