package com.devtiro.blog.repository;

import com.devtiro.blog.entity.QuotationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuotationItemRepository extends JpaRepository<QuotationItem, Long> {

    List<QuotationItem> findByQuotationIdOrderByIdAsc(Long quotationId);
}
