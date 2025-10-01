package com.duong.LMS.course.controller;

import com.duong.LMS.course.dto.request.ManageCourseRequest;
import com.duong.LMS.course.dto.response.CourseDetailResponse;
import com.duong.LMS.course.dto.response.CourseListResponse;
import com.duong.LMS.course.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @PatchMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> manageCourse(
            @RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
            @RequestPart("courseData") @Valid ManageCourseRequest courseData
    ) throws BadRequestException {
        boolean courseIdIsEmpty = courseData.getCourseId() == null || courseData.getCourseId().toString().isEmpty();

        if (courseIdIsEmpty && (thumbnailFile == null || thumbnailFile.isEmpty())) {
             throw new BadRequestException("Thumbnail file is required!");
        }

        this.courseService.manageCourse(thumbnailFile, courseData);
        return ResponseEntity.status(HttpStatus.OK).body("Success");
    }

    @GetMapping
    public ResponseEntity<Page<CourseListResponse>> getCourseList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        Page<CourseListResponse> courses = this.courseService.getCourseList(page, size, sortBy, sortDirection);

        return ResponseEntity.ok(courses);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<CourseDetailResponse> getCourseDetails(@PathVariable UUID id) {
        CourseDetailResponse courseDetails = this.courseService.getCourseDetails(id);
        return ResponseEntity.ok(courseDetails);
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable UUID id) {
        this.courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
