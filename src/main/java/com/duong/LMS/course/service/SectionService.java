package com.duong.LMS.course.service;

import com.duong.LMS.course.dto.request.ManageSectionRequest;

import java.util.UUID;

public interface SectionService {
    boolean manageSection(UUID courseId, ManageSectionRequest manageSectionRequest);
}
