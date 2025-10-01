package com.duong.LMS.course.controller;

import com.duong.LMS.course.dto.request.ManageSectionRequest;
import com.duong.LMS.course.service.SectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/courses/{courseId}/sections")
@RequiredArgsConstructor
public class SectionController {
    private final SectionService sectionService;

    @PatchMapping()
    public ResponseEntity<String> manageSection(
            @PathVariable UUID courseId,
            @Valid @RequestBody ManageSectionRequest manageSectionRequest
    ) {

        this.sectionService.manageSection(courseId, manageSectionRequest);
        return ResponseEntity.status(HttpStatus.OK).body("Success");
    }
}
