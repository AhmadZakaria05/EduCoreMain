package com.devtiro.blog.controller;

import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.request.*;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import com.devtiro.blog.service.CustomerRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class CustomerRequestController {
    private final CustomerRequestService requests;

    public CustomerRequestController(CustomerRequestService requests) {
        this.requests = requests;
    }

    @PostMapping("/api/requests")
    public ResponseEntity<CustomerRequestResponse> submit(@Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requests.submit(request));
    }

    @PostMapping("/api/requests/track")
    public PublicRequestStatusResponse track(@Valid @RequestBody TrackCustomerRequestRequest request) {
        return requests.track(request);
    }

    @GetMapping("/api/admin/requests")
    public Page<CustomerRequestResponse> search(
            @RequestParam(required = false) RequestType type,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return requests.searchForAdmin(type, status, keyword, pageable);
    }

    @GetMapping("/api/admin/requests/{id}")
    public CustomerRequestResponse getForAdmin(@PathVariable Long id) {
        return requests.getForAdmin(id);
    }

    @PatchMapping("/api/admin/requests/{id}")
    public CustomerRequestResponse update(@PathVariable Long id,
                                          @Valid @RequestBody UpdateCustomerRequest request,
                                          @AuthenticationPrincipal AdminUserResponse admin) {
        return requests.update(id, request, admin.id());
    }
}
