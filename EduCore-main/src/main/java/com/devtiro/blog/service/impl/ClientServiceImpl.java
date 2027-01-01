package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.client.ClientRequest;
import com.devtiro.blog.dto.client.ClientResponse;
import com.devtiro.blog.entity.Client;
import com.devtiro.blog.repository.ClientRepository;
import com.devtiro.blog.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clients;
    private final ServiceMapper mapper;

    public ClientServiceImpl(ClientRepository clients, ServiceMapper mapper) {
        this.clients = clients;
        this.mapper = mapper;
    }

    @Override
    public ClientResponse create(ClientRequest request) {
        ensureUnique(request, null);
        Client c = new Client();
        apply(c, request);
        return mapper.client(clients.save(c));
    }

    @Override
    public ClientResponse update(Long id, ClientRequest request) {
        Client c = clients.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found: " + id));
        ensureUnique(request, id);
        apply(c, request);
        return mapper.client(clients.save(c));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return clients.findById(id).map(mapper::client)
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponse> search(String keyword, Pageable pageable) {
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return clients.search(normalized, pageable).map(mapper::client);
    }

    private void ensureUnique(ClientRequest r, Long id) {
        if (r.email() != null) clients.findByEmailIgnoreCase(r.email()).filter(c -> !c.getId().equals(id))
                .ifPresent(c -> { throw new IllegalArgumentException("Client email already exists"); });
        if (r.phone() != null) clients.findByPhone(r.phone()).filter(c -> !c.getId().equals(id))
                .ifPresent(c -> { throw new IllegalArgumentException("Client phone already exists"); });
    }

    private void apply(Client c, ClientRequest r) {
        c.setName(r.name()); c.setEmail(r.email()); c.setPhone(r.phone()); c.setOrganization(r.organization());
        c.setCity(r.city()); c.setCountry(r.country()); c.setOrganizationType(r.organizationType());
    }
}
