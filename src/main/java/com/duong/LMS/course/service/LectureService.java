package com.duong.LMS.course.service;

import com.duong.LMS.course.dto.request.ManageLectureRequest;
import org.apache.coyote.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface LectureService {
    boolean manageLecture(MultipartFile videoFile, UUID sectionId, ManageLectureRequest manageLectureRequest) throws BadRequestException;
    void deleteLecture(UUID lectureId);
}
