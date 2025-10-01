package com.duong.LMS.course.dto.response;

import com.duong.LMS.course.entity.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectureResourceResponse {
    private UUID id;
    private ResourceType type;  // PDF, ZIP, CODE, ...
    private String title;
    private String url;
}
