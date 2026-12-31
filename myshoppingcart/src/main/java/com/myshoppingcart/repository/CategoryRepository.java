
package com.myshoppingcart.repository;

import com.myshoppingcart.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);

    List<Category> findByActiveTrue();

    List<Category> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    List<Category> findByParentCategoryIsNullAndActiveTrue();

    List<Category> findByParentCategoryIdAndActiveTrue(Long parentId);

    Optional<Category> findByIdAndActiveTrue(Long id);
}
