package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.dashboard.DashboardResponse;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import com.devtiro.blog.repository.*;
import com.devtiro.blog.service.DashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {
    private final CustomerRequestRepository requests;
    private final ProductRepository products;
    private final RequestAttachmentRepository attachments;
    private final RequestStatusHistoryRepository histories;
    private final ServiceMapper mapper;

    public DashboardServiceImpl(CustomerRequestRepository requests, ProductRepository products,
                                RequestAttachmentRepository attachments, RequestStatusHistoryRepository histories,
                                ServiceMapper mapper) {
        this.requests = requests;
        this.products = products;
        this.attachments = attachments;
        this.histories = histories;
        this.mapper = mapper;
    }

    @Override
    public DashboardResponse getOverview() {
        var byStatus = new LinkedHashMap<String, Long>();
        for (RequestStatus status : RequestStatus.values()) byStatus.put(status.name(), requests.countByStatus(status));
        var byType = new LinkedHashMap<String, Long>();
        for (RequestType type : RequestType.values()) byType.put(type.name(), requests.countByRequestType(type));
        var recent = requests.findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(r -> mapper.customerRequest(r, attachments.findByRequestId(r.getId()),
                        histories.findByRequestIdOrderByCreatedAtAsc(r.getId())))
                .getContent();
        return new DashboardResponse(requests.countByStatus(RequestStatus.NEW),
                requests.countByRequestType(RequestType.CATALOGUE_ORDER),
                requests.countByRequestType(RequestType.CUSTOM_MANUFACTURING_RFQ),
                products.countByPublishedTrueAndDeletedFalse(), byStatus, byType, recent);
    }
}
