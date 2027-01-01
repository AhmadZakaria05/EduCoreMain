package com.devtiro.blog.repository;

import com.devtiro.blog.entity.Category;
import com.devtiro.blog.enums.CategoryCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCode(CategoryCode code);

    Optional<Category> findBySlug(String slug);
}
