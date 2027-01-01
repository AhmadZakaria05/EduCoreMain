package com.devtiro.blog.repository;

import com.devtiro.blog.entity.CustomerRequest;
import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRequestRepository extends JpaRepository<CustomerRequest, Long> {

    Optional<CustomerRequest> findByReferenceNumber(String referenceNumber);

    Optional<CustomerRequest> findByReferenceNumberAndContactEmailIgnoreCase(
            String referenceNumber,
            String contactEmail);

    Optional<CustomerRequest> findByReferenceNumberAndContactPhone(
            String referenceNumber,
            String contactPhone);

    @Query("""
            select r from CustomerRequest r
            where (:requestType is null or r.requestType = :requestType)
              and (:status is null or r.status = :status)
              and (:keyword is null or lower(r.referenceNumber) like lower(concat('%', :keyword, '%'))
                   or lower(r.contactName) like lower(concat('%', :keyword, '%'))
                   or lower(r.contactEmail) like lower(concat('%', :keyword, '%'))
                   or r.contactPhone like concat('%', :keyword, '%'))
            """)
    Page<CustomerRequest> searchRequests(
            @Param("requestType") RequestType requestType,
            @Param("status") RequestStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    long countByStatus(RequestStatus status);

    long countByRequestType(RequestType requestType);
}
