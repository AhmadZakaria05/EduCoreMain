package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.audit.AuditLogResponse;
import com.devtiro.blog.dto.caseStudy.CaseStudyResponse;
import com.devtiro.blog.dto.category.CategoryResponse;
import com.devtiro.blog.dto.client.ClientResponse;
import com.devtiro.blog.dto.cms.CmsPageResponse;
import com.devtiro.blog.dto.cms.FaqResponse;
import com.devtiro.blog.dto.impact.ImpactMetricResponse;
import com.devtiro.blog.dto.notification.AdminNotificationResponse;
import com.devtiro.blog.dto.product.*;
import com.devtiro.blog.dto.quotation.QuotationItemResponse;
import com.devtiro.blog.dto.quotation.QuotationResponse;
import com.devtiro.blog.dto.request.*;
import com.devtiro.blog.dto.setting.SystemSettingResponse;
import com.devtiro.blog.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ServiceMapper {
    public CategoryResponse category(Category c) {
        return new CategoryResponse(c.getId(), c.getCode(), c.getNameEn(), c.getNameAr(),
                c.getDescriptionEn(), c.getDescriptionAr(), c.getSlug(), c.isActive(),
                c.getCreatedAt(), c.getUpdatedAt());
    }

    public CategorySummaryResponse categorySummary(Category c) {
        return new CategorySummaryResponse(c.getId(), c.getCode(), c.getNameEn(), c.getNameAr(), c.getSlug());
    }

    public ProductResponse product(Product p, List<ProductImage> images, List<ProductOption> options) {
        return new ProductResponse(p.getId(), p.getTitleEn(), p.getTitleAr(), p.getSlug(),
                p.getDescriptionEn(), p.getDescriptionAr(), p.getSpecificationsEn(), p.getSpecificationsAr(),
                categorySummary(p.getCategory()), p.getAvailabilityStatus(), p.getPricingMode(),
                p.getFixedPrice(), p.getEstimatedMinPrice(), p.getEstimatedMaxPrice(), p.getCurrency(),
                p.getEstimatedLeadTimeDays(), p.isPublished(), p.isDeleted(),
                images.stream().map(this::productImage).toList(),
                options.stream().map(this::productOption).toList(), p.getCreatedAt(), p.getUpdatedAt());
    }

    public ProductSummaryResponse productSummary(Product p, ProductImage image) {
        return new ProductSummaryResponse(p.getId(), p.getTitleEn(), p.getTitleAr(), p.getSlug(),
                categorySummary(p.getCategory()), p.getAvailabilityStatus(), p.getPricingMode(),
                p.getFixedPrice(), p.getEstimatedMinPrice(), p.getEstimatedMaxPrice(), p.getCurrency(),
                image == null ? null : image.getImageUrl(), image != null && image.isConceptualRender(),
                p.isPublished());
    }

    public ProductImageResponse productImage(ProductImage i) {
        return new ProductImageResponse(i.getId(), i.getImageUrl(), i.getAltTextEn(), i.getAltTextAr(),
                i.isConceptualRender(), i.isPrimaryImage(), i.getDisplayOrder());
    }

    public ProductOptionResponse productOption(ProductOption o) {
        return new ProductOptionResponse(o.getId(), o.getNameEn(), o.getNameAr(), o.getType(),
                o.getAllowedValuesJson(), o.getPriceDelta(), o.getPriceMultiplier(), o.isRequired(),
                o.getDisplayOrder());
    }

    public ClientResponse client(Client c) {
        return new ClientResponse(c.getId(), c.getName(), c.getEmail(), c.getPhone(), c.getOrganization(),
                c.getCity(), c.getCountry(), c.getOrganizationType(), c.getCreatedAt(), c.getUpdatedAt());
    }

    public RequestAttachmentResponse attachment(RequestAttachment a) {
        return new RequestAttachmentResponse(a.getId(), a.getOriginalFileName(), a.getMimeType(),
                a.getFileSize(), a.getCreatedAt());
    }

    public RequestStatusHistoryResponse history(RequestStatusHistory h) {
        return new RequestStatusHistoryResponse(h.getId(), h.getStatus(),
                h.getActingAdmin() == null ? null : h.getActingAdmin().getId(),
                h.getInternalNote(), h.getClientFacingNote(), h.getCreatedAt());
    }

    public PublicStatusHistoryResponse publicHistory(RequestStatusHistory h) {
        return new PublicStatusHistoryResponse(h.getStatus(), h.getClientFacingNote(), h.getCreatedAt());
    }

    public CustomerRequestResponse customerRequest(CustomerRequest r, List<RequestAttachment> attachments,
                                                   List<RequestStatusHistory> history) {
        return new CustomerRequestResponse(r.getId(), r.getReferenceNumber(), r.getRequestType(), r.getStatus(),
                r.getClient() == null ? null : client(r.getClient()), r.getContactName(), r.getContactEmail(),
                r.getContactPhone(), r.getQuantity(), r.getTargetDeadline(), r.getDescription(),
                r.getSelectedOptionsJson(), r.getTechnicalBrief(),
                r.getProduct() == null ? null : productSummary(r.getProduct(), null),
                r.getAssignedAdmin() == null ? null : r.getAssignedAdmin().getId(), r.getSourcePage(),
                attachments.stream().map(this::attachment).toList(),
                history.stream().map(this::history).toList(), r.getCreatedAt(), r.getUpdatedAt());
    }

    public QuotationItemResponse quotationItem(QuotationItem i) {
        return new QuotationItemResponse(i.getId(), i.getDescriptionEn(), i.getDescriptionAr(),
                i.getQuantity(), i.getUnitPrice(), i.getLineTotal());
    }

    public QuotationResponse quotation(Quotation q, List<QuotationItem> items) {
        return new QuotationResponse(q.getId(), q.getRequest().getId(), q.getRequest().getReferenceNumber(),
                q.getQuotationNumber(), q.getStatus(), q.getValidUntil(), q.getDesignFee(), q.getSubtotal(),
                q.getTotal(), q.getCurrency(), q.getTermsEn(), q.getTermsAr(), q.getPdfFilePath(),
                items.stream().map(this::quotationItem).toList(), q.getCreatedAt(), q.getUpdatedAt());
    }

    public AdminUserResponse admin(AdminUser a) {
        return new AdminUserResponse(a.getId(), a.getName(), a.getEmail(), a.getRole(), a.isActive(),
                a.getLastLoginAt(), a.getCreatedAt(), a.getUpdatedAt());
    }

    public CmsPageResponse cmsPage(CmsPage p) {
        return new CmsPageResponse(p.getId(), p.getPageKey(), p.getLocale(), p.getTitle(), p.getContent(),
                p.isPublished(), p.getCreatedAt(), p.getUpdatedAt());
    }

    public FaqResponse faq(Faq f) {
        return new FaqResponse(f.getId(), f.getQuestionEn(), f.getQuestionAr(), f.getAnswerEn(),
                f.getAnswerAr(), f.getDisplayOrder(), f.isPublished(), f.getCreatedAt(), f.getUpdatedAt());
    }

    public CaseStudyResponse caseStudy(CaseStudy c) {
        return new CaseStudyResponse(c.getId(), c.getTitleEn(), c.getTitleAr(), c.getCategoryTrack(),
                c.getBackgroundEn(), c.getBackgroundAr(), c.getIdentifiedNeedEn(), c.getIdentifiedNeedAr(),
                c.getSolutionEn(), c.getSolutionAr(), c.getEducoreRoleEn(), c.getEducoreRoleAr(),
                c.getStatus(), c.getVerifiedEvidenceEn(), c.getVerifiedEvidenceAr(),
                c.getLimitationsNextStepsEn(), c.getLimitationsNextStepsAr(), c.isPublished(),
                c.getCreatedAt(), c.getUpdatedAt());
    }

    public ImpactMetricResponse impactMetric(ImpactMetric m) {
        return new ImpactMetricResponse(m.getId(), m.getCaseStudy() == null ? null : m.getCaseStudy().getId(),
                m.getMetricKey(), m.getLabelEn(), m.getLabelAr(), m.getMetricValue(),
                m.getVerificationMethodEn(), m.getVerificationMethodAr(), m.isApproved(),
                m.getCreatedAt(), m.getUpdatedAt());
    }

    public SystemSettingResponse setting(SystemSetting s) {
        return new SystemSettingResponse(s.getSettingKey(), s.getSettingValue(), s.isEditableByAdmin(),
                s.getCreatedAt(), s.getUpdatedAt());
    }

    public AuditLogResponse audit(AuditLog a) {
        return new AuditLogResponse(a.getId(), a.getAdmin() == null ? null : a.getAdmin().getId(),
                a.getAdmin() == null ? null : a.getAdmin().getName(), a.getAction(), a.getEntityType(),
                a.getEntityId(), a.getDetails(), a.getIpAddress(), a.getCreatedAt());
    }

    public AdminNotificationResponse notification(AdminNotification n) {
        return new AdminNotificationResponse(n.getId(), n.getTitle(), n.getMessage(), n.getLink(),
                n.isRead(), n.getRecipient() == null ? null : n.getRecipient().getId(), n.getCreatedAt());
    }
}
