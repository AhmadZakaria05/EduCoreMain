package com.devtiro.blog.repository;

import com.devtiro.blog.entity.CmsPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CmsPageRepository extends JpaRepository<CmsPage, Long> {

    Optional<CmsPage> findByPageKeyAndLocale(String pageKey, String locale);

    List<CmsPage> findByLocaleAndPublishedTrue(String locale);
}
