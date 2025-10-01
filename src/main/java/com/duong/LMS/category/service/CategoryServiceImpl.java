package com.duong.LMS.category.service;

import com.duong.LMS.category.dto.request.UpdateCategoryRequest;
import com.duong.LMS.category.entity.Category;
import com.duong.LMS.category.exception.CategoryAlreadyExistsException;
import com.duong.LMS.category.mapper.CategoryMapper;
import com.duong.LMS.category.repository.CategoryRepository;
import com.duong.LMS.category.dto.response.CategoryResponse;
import com.duong.LMS.category.dto.request.CreateCategoryRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryResponse createCategory(CreateCategoryRequest createCategoryRequest) {
        if (categoryRepository.existsByNameIgnoreCase(createCategoryRequest.getName())) {
            throw new CategoryAlreadyExistsException("Category with name '" + createCategoryRequest.getName() + "' already exists");
        }

        Category categoryEntity = this.categoryRepository.save(categoryMapper.toEntity(createCategoryRequest));
        return categoryMapper.toResponse(categoryEntity);
    }

    @Override
    public CategoryResponse updateCategory(UUID id, UpdateCategoryRequest request) {
        Category entity = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));

        String newName = request.getName().trim();
        if (!newName.equalsIgnoreCase(entity.getName())
                    && categoryRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
                throw new CategoryAlreadyExistsException("Category with name '" + newName + "' already exists");
        }
        entity.setName(newName);

        Category saved = categoryRepository.save(entity);
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategoryList() {
        List<Category> categoryEntities = this.categoryRepository.findAll();

        return categoryEntities.stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public void deleteCategory(UUID id) {
        Optional<Category> category = categoryRepository.findById(id);
        if(category.isEmpty()) return;

        if(!category.get().getCourses().isEmpty()) {
            throw new IllegalStateException("Category has courses");
        }

        categoryRepository.deleteById(id);
    }
}
