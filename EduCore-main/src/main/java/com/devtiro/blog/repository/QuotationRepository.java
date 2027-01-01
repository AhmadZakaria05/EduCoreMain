package com.devtiro.blog.repository;

import com.devtiro.blog.entity.Quotation;
import com.devtiro.blog.enums.QuotationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    Optional<Quotation> findByQuotationNumber(String quotationNumber);

    List<Quotation> findByRequestIdOrderByCreatedAtDesc(Long requestId);

    List<Quotation> findByStatus(QuotationStatus status);
}
