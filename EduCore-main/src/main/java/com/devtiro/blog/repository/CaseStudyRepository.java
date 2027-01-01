package com.devtiro.blog.repository;

import com.devtiro.blog.entity.CaseStudy;
import com.devtiro.blog.enums.CaseStudyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaseStudyRepository extends JpaRepository<CaseStudy, Long> {

    List<CaseStudy> findByPublishedTrueOrderByCreatedAtDesc();

    List<CaseStudy> findByStatus(CaseStudyStatus status);

    Optional<CaseStudy> findByIdAndPublishedTrue(Long id);
}
