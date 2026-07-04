package com.elearning.models.dto;

import lombok.Data;

@Data
public class AddCourseRequest {
    private Long courseId;
    private Integer stepNumber;
}
