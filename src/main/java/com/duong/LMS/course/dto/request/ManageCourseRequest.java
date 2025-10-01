package com.duong.LMS.course.dto.request;

import com.duong.LMS.course.entity.CourseLevel;
import com.duong.LMS.course.entity.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManageCourseRequest {
    private UUID courseId;

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 50, message = "Title must be between 2 and 50 characters")
    private String title;

    @NotBlank(message = "Subtitle is required")
    @Size(min = 2, max = 150, message = "Subtitle must be between 2 and 150 characters")
    private String subtitle;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Course status is required")
    private CourseStatus status;

    @NotNull(message = "Course level is required")
    private CourseLevel level;

    @NotNull(message = "Category ID is required")
    private UUID categoryId;

    @Builder.Default
    @NotNull(message = "Objectives list cannot be null")
    private List<String> objectives = new ArrayList<>();
}
