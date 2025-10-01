package com.duong.LMS.course.dto.response;

import com.duong.LMS.category.dto.response.CategoryResponse;
import com.duong.LMS.course.entity.CourseLevel;
import com.duong.LMS.course.entity.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailResponse {
    private UUID id;
    private String title;
    private String subtitle;
    private String description;
    private String thumbnailUrl;
    private CourseStatus status;
    private CourseLevel level;
    private CategoryResponse category;
    private List<String> objectives;
    private List<SectionResponse> sections;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
