package com.devtiro.blog.repository;

import com.devtiro.blog.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmailIgnoreCase(String email);

    Optional<Client> findByPhone(String phone);

    @Query("""
            select c from Client c
            where (:keyword is null or lower(c.name) like lower(concat('%', :keyword, '%'))
                   or lower(c.email) like lower(concat('%', :keyword, '%'))
                   or lower(c.organization) like lower(concat('%', :keyword, '%')))
            """)
    Page<Client> search(@Param("keyword") String keyword, Pageable pageable);
}
