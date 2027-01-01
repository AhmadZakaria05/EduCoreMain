package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.request.*;
import com.devtiro.blog.entity.*;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import com.devtiro.blog.repository.*;
import com.devtiro.blog.service.CustomerRequestService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CustomerRequestServiceImpl implements CustomerRequestService {
    private final CustomerRequestRepository requests;
    private final RequestAttachmentRepository attachments;
    private final RequestStatusHistoryRepository histories;
    private final ProductRepository products;
    private final AdminUserRepository admins;
    private final ClientRepository clients;
    private final QuotationRepository quotations;
    private final QuotationItemRepository quotationItems;
    private final ServiceMapper mapper;

    public CustomerRequestServiceImpl(CustomerRequestRepository requests,
                                      RequestAttachmentRepository attachments,
                                      RequestStatusHistoryRepository histories,
                                      ProductRepository products, AdminUserRepository admins,
                                      ClientRepository clients, QuotationRepository quotations,
                                      QuotationItemRepository quotationItems, ServiceMapper mapper) {
        this.requests = requests;
        this.attachments = attachments;
        this.histories = histories;
        this.products = products;
        this.admins = admins;
        this.clients = clients;
        this.quotations = quotations;
        this.quotationItems = quotationItems;
        this.mapper = mapper;
    }

    @Override
    public CustomerRequestResponse submit(CreateCustomerRequest request) {
        if (!Boolean.TRUE.equals(request.privacyConsent()))
            throw new IllegalArgumentException("Privacy consent is required");
        CustomerRequest r = new CustomerRequest();
        r.setReferenceNumber(newReferenceNumber());
        r.setRequestType(request.requestType());
        r.setStatus(RequestStatus.NEW);
        r.setContactName(request.contactName());
        r.setContactEmail(request.contactEmail());
        r.setContactPhone(request.contactPhone());
        r.setQuantity(request.quantity());
        r.setTargetDeadline(request.targetDeadline());
        r.setDescription(request.description());
        r.setSelectedOptionsJson(request.selectedOptionsJson());
        r.setTechnicalBrief(request.technicalBrief());
        r.setPrivacyConsent(true);
        r.setSourcePage(request.sourcePage());
        if (request.productId() != null) {
            r.setProduct(products.findById(request.productId()).filter(p -> p.isPublished() && !p.isDeleted())
                    .orElseThrow(() -> new EntityNotFoundException("Published product not found")));
        }
        if ((request.contactEmail() != null && !request.contactEmail().isBlank())
                || (request.organization() != null && !request.organization().isBlank())) {
            Client client = request.contactEmail() == null || request.contactEmail().isBlank()
                    ? null : clients.findByEmailIgnoreCase(request.contactEmail()).orElse(null);
            if (client == null) {
                Client created = new Client();
                created.setName(request.contactName());
                created.setEmail(request.contactEmail());
                created.setPhone(request.contactPhone());
                created.setOrganization(request.organization());
                created.setCity(request.city());
                created.setCountry(request.country());
                created.setOrganizationType(request.organizationType());
                client = clients.save(created);
            }
            r.setClient(client);
        }
        CustomerRequest saved = requests.save(r);
        addHistory(saved, RequestStatus.NEW, null, null, null);
        return response(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerRequestResponse getForAdmin(Long id) {
        return response(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerRequestResponse> searchForAdmin(RequestType type, RequestStatus status,
                                                        String keyword, Pageable pageable) {
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return requests.searchRequests(type, status, normalized, pageable).map(this::response);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicRequestStatusResponse track(TrackCustomerRequestRequest request) {
        CustomerRequest r;
        if (request.email() != null && !request.email().isBlank()) {
            r = requests.findByReferenceNumberAndContactEmailIgnoreCase(request.referenceNumber(), request.email())
                    .orElseThrow(() -> new EntityNotFoundException("Request tracking details do not match"));
        } else if (request.phone() != null && !request.phone().isBlank()) {
            r = requests.findByReferenceNumberAndContactPhone(request.referenceNumber(), request.phone())
                    .orElseThrow(() -> new EntityNotFoundException("Request tracking details do not match"));
        } else {
            throw new IllegalArgumentException("Email or phone is required for tracking");
        }
        var history = histories.findByRequestIdOrderByCreatedAtAsc(r.getId());
        var quotationSummaries = quotations.findByRequestIdOrderByCreatedAtDesc(r.getId()).stream()
                .map(q -> new QuotationSummaryResponse(q.getId(), q.getQuotationNumber(), q.getStatus(),
                        q.getTotal(), q.getCurrency(), q.getValidUntil(), q.getCreatedAt()))
                .toList();
        return new PublicRequestStatusResponse(r.getReferenceNumber(), r.getStatus(),
                history.stream().map(mapper::publicHistory).toList(), quotationSummaries, r.getUpdatedAt());
    }

    @Override
    public CustomerRequestResponse update(Long id, UpdateCustomerRequest request, Long actingAdminId) {
        CustomerRequest r = find(id);
        AdminUser admin = actingAdminId == null ? null : admins.findById(actingAdminId)
                .orElseThrow(() -> new EntityNotFoundException("Admin user not found: " + actingAdminId));
        if (request.quantity() != null) r.setQuantity(request.quantity());
        if (request.targetDeadline() != null) r.setTargetDeadline(request.targetDeadline());
        if (request.description() != null) r.setDescription(request.description());
        if (request.selectedOptionsJson() != null) r.setSelectedOptionsJson(request.selectedOptionsJson());
        if (request.technicalBrief() != null) r.setTechnicalBrief(request.technicalBrief());
        if (request.assignedAdminId() != null) {
            r.setAssignedAdmin(admins.findById(request.assignedAdminId())
                    .orElseThrow(() -> new EntityNotFoundException("Admin user not found: " + request.assignedAdminId())));
        }
        if (request.status() != null && request.status() != r.getStatus()) {
            r.setStatus(request.status());
            addHistory(r, request.status(), admin, request.internalNote(), request.clientFacingNote());
        } else if (request.internalNote() != null || request.clientFacingNote() != null) {
            addHistory(r, r.getStatus(), admin, request.internalNote(), request.clientFacingNote());
        }
        return response(requests.save(r));
    }

    private CustomerRequest find(Long id) {
        return requests.findById(id).orElseThrow(() -> new EntityNotFoundException("Request not found: " + id));
    }

    private CustomerRequestResponse response(CustomerRequest r) {
        return mapper.customerRequest(r, attachments.findByRequestId(r.getId()),
                histories.findByRequestIdOrderByCreatedAtAsc(r.getId()));
    }

    private void addHistory(CustomerRequest r, RequestStatus status, AdminUser admin,
                            String internalNote, String clientFacingNote) {
        RequestStatusHistory h = new RequestStatusHistory();
        h.setRequest(r); h.setStatus(status); h.setActingAdmin(admin);
        h.setInternalNote(internalNote); h.setClientFacingNote(clientFacingNote);
        histories.save(h);
    }

    private String newReferenceNumber() {
        String reference;
        do {
            reference = "EC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } while (requests.findByReferenceNumber(reference).isPresent());
        return reference;
    }
}
