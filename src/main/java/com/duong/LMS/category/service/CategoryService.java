package com.duong.LMS.category.service;

import com.duong.LMS.category.dto.request.UpdateCategoryRequest;
import com.duong.LMS.category.dto.response.CategoryResponse;
import com.duong.LMS.category.dto.request.CreateCategoryRequest;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    CategoryResponse createCategory(CreateCategoryRequest createCategoryRequest);
    CategoryResponse updateCategory(UUID id, UpdateCategoryRequest updateCategoryRequest);
    List<CategoryResponse> getCategoryList();
    void deleteCategory(UUID id);
}
