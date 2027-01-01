package com.devtiro.blog.repository;

import com.devtiro.blog.entity.ProductOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {

    List<ProductOption> findByProductIdOrderByDisplayOrderAsc(Long productId);
}
