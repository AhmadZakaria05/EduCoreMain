package com.devtiro.blog.repository;

import com.devtiro.blog.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByPublishedTrueOrderByDisplayOrderAsc();
}
