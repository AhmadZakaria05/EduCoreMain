package com.devtiro.blog.controller;

import com.devtiro.blog.dto.dashboard.DashboardResponse;
import com.devtiro.blog.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {
    private final DashboardService dashboard;

    public DashboardController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping
    public DashboardResponse getOverview() {
        return dashboard.getOverview();
    }
}
