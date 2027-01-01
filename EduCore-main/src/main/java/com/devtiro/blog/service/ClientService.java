package com.devtiro.blog.service;

import com.devtiro.blog.dto.client.ClientRequest;
import com.devtiro.blog.dto.client.ClientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    ClientResponse create(ClientRequest request);
    ClientResponse update(Long id, ClientRequest request);
    ClientResponse getById(Long id);
    Page<ClientResponse> search(String keyword, Pageable pageable);
}
