
package com.myshoppingcart.service;

import com.myshoppingcart.dto.CategoryRequest;
import com.myshoppingcart.dto.CategoryResponse;
import com.myshoppingcart.entity.Category;
import com.myshoppingcart.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Create Category
    public CategoryResponse createCategory(CategoryRequest request) {

        validateCategory(request, null);

        Category category = new Category();

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setSlug(request.getSlug().trim().toLowerCase());
        category.setActive(true);

        if (request.getParentCategoryId() != null) {
            Category parent = getActiveCategoryEntity(
                    request.getParentCategoryId());

            category.setParentCategory(parent);
        }

        return mapToResponse(categoryRepository.save(category));
    }

    // Get All Categories
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Active Categories
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Category By ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = getActiveCategoryEntity(id);

        return mapToResponse(category);
    }

    // Search Category By Name
    @Transactional(readOnly = true)
    public List<CategoryResponse> searchCategories(String name) {

        return categoryRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Parent Categories
    @Transactional(readOnly = true)
    public List<CategoryResponse> getParentCategories() {

        return categoryRepository
                .findByParentCategoryIsNullAndActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Subcategories
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubCategories(Long parentId) {

        getActiveCategoryEntity(parentId);

        return categoryRepository
                .findByParentCategoryIdAndActiveTrue(parentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Category
    public CategoryResponse updateCategory(
            Long id, CategoryRequest request) {

        Category category = getActiveCategoryEntity(id);

        validateCategory(request, id);

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setSlug(request.getSlug().trim().toLowerCase());

        if (request.getParentCategoryId() == null) {
            category.setParentCategory(null);
        } else {
            if (id.equals(request.getParentCategoryId())) {
                throw new IllegalArgumentException(
                        "Category cannot be its own parent");
            }

            Category parent = getActiveCategoryEntity(
                    request.getParentCategoryId());

            category.setParentCategory(parent);
        }

        return mapToResponse(categoryRepository.save(category));
    }

    // Soft Delete Category
    public void deleteCategory(Long id) {

        Category category = getActiveCategoryEntity(id);

        List<Category> children =
                categoryRepository.findByParentCategoryIdAndActiveTrue(id);

        if (!children.isEmpty()) {
            throw new IllegalArgumentException(
                    "Delete or move subcategories before deleting this category");
        }

        category.setActive(false);

        categoryRepository.save(category);
    }

    // Find Active Category
    private Category getActiveCategoryEntity(Long id) {

        return categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Category not found with ID: " + id));
    }

    // Validate Category
    private void validateCategory(CategoryRequest request, Long id) {

        String name = request.getName().trim();
        String slug = request.getSlug().trim().toLowerCase();

        boolean duplicateName = id == null
                ? categoryRepository.existsByNameIgnoreCase(name)
                : categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);

        boolean duplicateSlug = id == null
                ? categoryRepository.existsBySlugIgnoreCase(slug)
                : categoryRepository.existsBySlugIgnoreCaseAndIdNot(slug, id);

        if (duplicateName) {
            throw new IllegalArgumentException(
                    "Category name already exists");
        }

        if (duplicateSlug) {
            throw new IllegalArgumentException(
                    "Category slug already exists");
        }
    }

    // Entity To Response DTO
    private CategoryResponse mapToResponse(Category category) {

        Long parentId = category.getParentCategory() == null
                ? null
                : category.getParentCategory().getId();

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getSlug(),
                parentId,
                category.getActive(),
                category.getCreatedAt()
        );
    }
}
