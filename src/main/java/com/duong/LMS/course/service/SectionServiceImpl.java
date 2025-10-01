package com.duong.LMS.course.service;

import com.duong.LMS.course.dto.request.ManageSectionRequest;
import com.duong.LMS.course.entity.Course;
import com.duong.LMS.course.entity.Section;
import com.duong.LMS.course.mapper.CourseMapper;
import com.duong.LMS.course.repository.CourseRepository;
import com.duong.LMS.course.repository.SectionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SectionServiceImpl implements SectionService{
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final CourseMapper courseMapper;

    @Override
    public boolean manageSection(UUID courseId, ManageSectionRequest request) {
        Course courseEntity = this.courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with ID: " + courseId));

        boolean sectionIdIsEmpty = request.getId() == null || request.getId().toString().isEmpty();

        // Create new section
        if(sectionIdIsEmpty) {
            Section newSectionEntity = this.courseMapper.toSectionEntity(request);
            courseEntity.addSection(newSectionEntity);
        } else {
            // Update existing section
            Section existingSectionEntity = this.sectionRepository.findById(request.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Section not found with id: " + request.getId()));
            existingSectionEntity.setTitle(request.getTitle());
            existingSectionEntity.setDescription(request.getDescription());
            this.sectionRepository.save(existingSectionEntity);
        }

        return true;
    }
}
