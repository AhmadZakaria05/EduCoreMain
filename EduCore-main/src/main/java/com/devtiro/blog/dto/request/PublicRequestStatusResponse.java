package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.RequestStatus;

import java.time.LocalDateTime;
import java.util.List;

public record PublicRequestStatusResponse(
        String referenceNumber,
        RequestStatus status,
        List<PublicStatusHistoryResponse> statusHistory,
        List<QuotationSummaryResponse> quotations,
        LocalDateTime updatedAt
) {
}
