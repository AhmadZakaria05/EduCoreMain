package com.devtiro.blog.service;

import com.devtiro.blog.dto.request.*;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerRequestService {
    CustomerRequestResponse submit(CreateCustomerRequest request);
    CustomerRequestResponse getForAdmin(Long id);
    Page<CustomerRequestResponse> searchForAdmin(RequestType type, RequestStatus status, String keyword, Pageable pageable);
    PublicRequestStatusResponse track(TrackCustomerRequestRequest request);
    CustomerRequestResponse update(Long id, UpdateCustomerRequest request, Long actingAdminId);
}
