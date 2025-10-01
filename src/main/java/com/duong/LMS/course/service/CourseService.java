package com.duong.LMS.course.service;

import com.duong.LMS.course.dto.request.ManageCourseRequest;
import com.duong.LMS.course.dto.response.CourseDetailResponse;
import com.duong.LMS.course.dto.response.CourseListResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface CourseService {
    boolean manageCourse(MultipartFile thumbnailFile, ManageCourseRequest manageCourseRequest);
    void deleteCourse(UUID courseId);
    Page<CourseListResponse> getCourseList(int page, int size, String sortBy, String sortDirection);
    CourseDetailResponse getCourseDetails(UUID id);
}
