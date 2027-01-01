package com.devtiro.blog.dto.request;

import com.devtiro.blog.dto.client.ClientResponse;
import com.devtiro.blog.dto.product.ProductSummaryResponse;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CustomerRequestResponse(
        Long id,
        String referenceNumber,
        RequestType requestType,
        RequestStatus status,
        ClientResponse client,
        String contactName,
        String contactEmail,
        String contactPhone,
        Integer quantity,
        LocalDate targetDeadline,
        String description,
        String selectedOptionsJson,
        String technicalBrief,
        ProductSummaryResponse product,
        Long assignedAdminId,
        String sourcePage,
        List<RequestAttachmentResponse> attachments,
        List<RequestStatusHistoryResponse> statusHistory,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
