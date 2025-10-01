package com.duong.LMS.course.controller;

import com.duong.LMS.course.dto.request.ManageLectureRequest;
import com.duong.LMS.course.service.LectureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/courses/{courseId}/sections/{sectionId}/lectures")
@RequiredArgsConstructor
public class LectureController {
    private final LectureService lectureService;

    @PatchMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> manageLecture(
            @PathVariable UUID courseId,
            @PathVariable UUID sectionId,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            @RequestPart("lectureData") @Valid ManageLectureRequest lectureData
    ) throws BadRequestException {
        System.out.println("Manage Lecture");
        this.lectureService.manageLecture(videoFile, sectionId, lectureData);
        return ResponseEntity.status(HttpStatus.OK).body("Success");
    }

    @DeleteMapping(path = "/{lectureId}")
    public ResponseEntity<Void> deleteLecture(@PathVariable UUID lectureId) {
        this.lectureService.deleteLecture(lectureId);
        return ResponseEntity.noContent().build();
    }
}
