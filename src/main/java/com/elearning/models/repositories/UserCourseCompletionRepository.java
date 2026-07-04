package com.elearning.models.repositories;

import com.elearning.models.entities.UserCourseCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCourseCompletionRepository extends JpaRepository<UserCourseCompletion, Long> {
    Optional<UserCourseCompletion> findByUserIdAndCourseId(Long userId, Long courseId);
}
