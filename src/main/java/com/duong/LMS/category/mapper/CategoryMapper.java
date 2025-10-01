package com.duong.LMS.category.mapper;

import com.duong.LMS.category.dto.response.CategoryResponse;
import com.duong.LMS.category.dto.request.CreateCategoryRequest;
import com.duong.LMS.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {
    Category toEntity(CreateCategoryRequest categoryRequest);
    CategoryResponse toResponse(Category categoryEntity);
}
