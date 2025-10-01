package com.duong.LMS.course.mapper;

import com.duong.LMS.shared.service.S3Service;
import com.duong.LMS.category.mapper.CategoryMapper;
import com.duong.LMS.course.dto.request.ManageSectionRequest;
import com.duong.LMS.course.dto.response.CourseDetailResponse;
import com.duong.LMS.course.dto.response.CourseListResponse;
import com.duong.LMS.course.entity.Course;
import com.duong.LMS.course.entity.Section;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class CourseMapper {
    @Autowired
    protected S3Service s3Service;

    @Mapping(target = "thumbnailUrl", source = "thumbnail", qualifiedByName = "thumbnailToUrl")
    public abstract CourseListResponse toCourseListResponse(Course entity);

    @Mapping(target = "thumbnailUrl", source = "thumbnail", qualifiedByName = "thumbnailToUrl")
    public abstract CourseDetailResponse toCourseDetailResponse(Course entity);

    public abstract Section toSectionEntity(ManageSectionRequest sectionRequest);

    @Named("thumbnailToUrl")
    protected String thumbnailToUrl(String thumbnail) {
        if (thumbnail == null || thumbnail.isEmpty()) {
            return null;
        }
        return this.s3Service.getSignedUrl(thumbnail, 10);
    }
}

