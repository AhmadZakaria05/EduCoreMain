package com.devtiro.blog.controller;

import com.devtiro.blog.dto.cms.CmsPageRequest;
import com.devtiro.blog.dto.cms.CmsPageResponse;
import com.devtiro.blog.service.CmsPageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CmsPageController {
    private final CmsPageService pages;

    public CmsPageController(CmsPageService pages) {
        this.pages = pages;
    }

    @GetMapping("/api/cms/pages")
    public List<CmsPageResponse> getPublished(@RequestParam String locale) {
        return pages.getPublished(locale);
    }

    @GetMapping("/api/cms/pages/{pageKey}")
    public CmsPageResponse get(@PathVariable String pageKey, @RequestParam String locale) {
        return pages.getPublishedPage(pageKey, locale);
    }

    @GetMapping("/api/admin/cms/pages/{pageKey}")
    public CmsPageResponse getForAdmin(@PathVariable String pageKey, @RequestParam String locale) {
        return pages.get(pageKey, locale);
    }

    @PutMapping("/api/admin/cms/pages")
    public CmsPageResponse save(@Valid @RequestBody CmsPageRequest request) {
        return pages.save(request);
    }
}
