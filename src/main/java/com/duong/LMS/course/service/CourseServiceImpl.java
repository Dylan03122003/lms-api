package com.duong.LMS.course.service;

import com.duong.LMS.category.entity.Category;
import com.duong.LMS.course.entity.Course;
import com.duong.LMS.shared.service.S3Service;
import com.duong.LMS.category.repository.CategoryRepository;
import com.duong.LMS.course.dto.request.ManageCourseRequest;
import com.duong.LMS.course.dto.response.CourseDetailResponse;
import com.duong.LMS.course.dto.response.CourseListResponse;
import com.duong.LMS.course.mapper.CourseMapper;
import com.duong.LMS.course.repository.CourseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final CourseMapper courseMapper;
    private final S3Service s3Service;

    @Override
    public boolean manageCourse(MultipartFile thumbnailFile, ManageCourseRequest request) {
        boolean courseIdIsEmpty = request.getCourseId() == null || request.getCourseId().toString().isEmpty();

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + request.getCategoryId()));

        if(courseIdIsEmpty) {
            String uniqueThumbnailKey = this.s3Service.generateUniqueKey(thumbnailFile);
            this.s3Service.uploadFile(uniqueThumbnailKey, thumbnailFile);

            Course newCourse = Course.builder()
                    .title(request.getTitle())
                    .subtitle(request.getSubtitle())
                    .level(request.getLevel())
                    .status(request.getStatus())
                    .description(request.getDescription())
                    .objectives(request.getObjectives())
                    .thumbnail(uniqueThumbnailKey)
                    .category(category)
                    .build();
            courseRepository.save(newCourse);

        } else {
            Course existingCourse = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new EntityNotFoundException("Course not found with ID: " + request.getCourseId()));
            if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
               this.s3Service.uploadFile(existingCourse.getThumbnail(), thumbnailFile);
            }
            existingCourse.setTitle(request.getTitle());
            existingCourse.setSubtitle(request.getSubtitle());
            existingCourse.setLevel(request.getLevel());
            existingCourse.setStatus(request.getStatus());
            existingCourse.setDescription(request.getDescription());
            existingCourse.setObjectives(request.getObjectives());
            existingCourse.setCategory(category);

            courseRepository.save(existingCourse);
        }
        return true;
    }

    @Override
    public void deleteCourse(UUID courseId) {
        this.courseRepository.deleteById(courseId);
    }

    @Override
    public Page<CourseListResponse> getCourseList(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Course> coursePage = courseRepository.findAll(pageable);

        return coursePage.map(courseMapper::toCourseListResponse);
    }

    @Override
    public CourseDetailResponse getCourseDetails(UUID id) {
        Course courseEntity = this.courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        return this.courseMapper.toCourseDetailResponse(courseEntity);
    }

}
