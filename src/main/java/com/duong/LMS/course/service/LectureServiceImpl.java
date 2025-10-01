package com.duong.LMS.course.service;

import com.duong.LMS.course.entity.Lecture;
import com.duong.LMS.course.entity.Section;
import com.duong.LMS.shared.service.S3Service;
import com.duong.LMS.course.dto.request.ManageLectureRequest;
import com.duong.LMS.course.repository.LectureRepository;
import com.duong.LMS.course.repository.SectionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional
public class LectureServiceImpl implements LectureService{
    private final S3Service s3Service;
    private final SectionRepository sectionRepository;
    private final LectureRepository lectureRepository;

    @Override
    public boolean manageLecture(MultipartFile videoFile, UUID sectionId, ManageLectureRequest request) throws BadRequestException {
        boolean lectureIdIsEmpty = request.getId() == null || request.getId().toString().isEmpty();
        Section sectionEntity = this.sectionRepository.findById(sectionId)
                .orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + sectionId));

        if(lectureIdIsEmpty && (videoFile == null || videoFile.isEmpty())) throw new BadRequestException("Video file is required!");

        // Create new lecture
        if(lectureIdIsEmpty) {
            String uniqueVideoKey = this.s3Service.generateUniqueKey(videoFile);
            this.s3Service.uploadFile(uniqueVideoKey, videoFile);
            Lecture newLectureEntity = Lecture.builder()
                    .title(request.getTitle())
                    .durationSeconds(request.getDurationSeconds())
                    .videoKey(uniqueVideoKey)
                    .section(sectionEntity)
                    .build();
            this.lectureRepository.save(newLectureEntity);
        } else {
            Lecture existingLectureEntity = this.lectureRepository.findById(request.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Lecture not found with id: " + request.getId()));
            if (videoFile != null && !videoFile.isEmpty()) {
                this.s3Service.uploadFile(existingLectureEntity.getVideoKey(), videoFile);
            }

            existingLectureEntity.setTitle(request.getTitle());
            existingLectureEntity.setDurationSeconds(request.getDurationSeconds());

            this.lectureRepository.save(existingLectureEntity);
        }
        return true;
    }

    @Override
    public void deleteLecture(UUID lectureId) {
        Lecture lecture = this.lectureRepository.findById(lectureId)
                .orElseThrow(() -> new EntityNotFoundException("Lecture not found with ID " + lectureId));
        this.s3Service.deleteObject(lecture.getVideoKey());
//        this.lectureRepository.delete(lecture);
        // Delete S3 object asynchronously (fire-and-forget)
        CompletableFuture.runAsync(() -> {
            try {
                this.s3Service.deleteObject(lecture.getVideoKey());
            } catch (Exception e) {
                // Log the error - you might want to implement retry logic
                System.out.println("Failed to delete S3 object with key: " + lecture.getVideoKey());
            }
        });
    }
}
