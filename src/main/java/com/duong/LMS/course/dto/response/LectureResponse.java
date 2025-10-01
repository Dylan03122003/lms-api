package com.duong.LMS.course.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectureResponse {
    private UUID id;
    private String title;
    private Integer durationSeconds;   // e.g., 5*60 + 20 = 320
    private String videoUrl;
    private List<LectureResourceResponse> lectureResources;
}
