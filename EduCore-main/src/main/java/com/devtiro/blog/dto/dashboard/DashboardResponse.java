package com.devtiro.blog.dto.dashboard;

import com.devtiro.blog.dto.request.CustomerRequestResponse;

import java.util.Map;

public record DashboardResponse(
        long newRequests,
        long catalogueOrders,
        long customServiceRfqs,
        long activeProducts,
        Map<String, Long> requestsByStatus,
        Map<String, Long> recentInquiriesByType,
        java.util.List<CustomerRequestResponse> recentRequests
) {
}
