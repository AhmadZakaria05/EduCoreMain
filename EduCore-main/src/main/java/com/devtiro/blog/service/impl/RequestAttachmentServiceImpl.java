package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.attachment.RequestAttachmentUploadRequest;
import com.devtiro.blog.dto.attachment.RequestAttachmentUploadResponse;
import com.devtiro.blog.entity.RequestAttachment;
import com.devtiro.blog.repository.CustomerRequestRepository;
import com.devtiro.blog.repository.RequestAttachmentRepository;
import com.devtiro.blog.service.RequestAttachmentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RequestAttachmentServiceImpl implements RequestAttachmentService {
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private final RequestAttachmentRepository attachments;
    private final CustomerRequestRepository requests;
    private final Path storageDirectory;

    public RequestAttachmentServiceImpl(RequestAttachmentRepository attachments,
                                        CustomerRequestRepository requests,
                                        @Value("${educore.uploads-directory:uploads}") String storageDirectory) {
        this.attachments = attachments;
        this.requests = requests;
        this.storageDirectory = Path.of(storageDirectory).toAbsolutePath().normalize();
    }

    @Override
    public RequestAttachmentUploadResponse upload(RequestAttachmentUploadRequest request) {
        var file = request.file();
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Attachment file is empty");
        if (file.getSize() > MAX_FILE_SIZE) throw new IllegalArgumentException("Attachment exceeds the 10 MB limit");
        var customerRequest = requests.findById(request.requestId())
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + request.requestId()));
        String storedName = UUID.randomUUID().toString();
        Path target = storageDirectory.resolve(storedName).normalize();
        if (!target.startsWith(storageDirectory)) throw new IllegalStateException("Invalid attachment storage path");
        try {
            Files.createDirectories(storageDirectory);
            try (var input = file.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store request attachment", e);
        }
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null
                ? "attachment" : file.getOriginalFilename());
        RequestAttachment attachment = new RequestAttachment();
        attachment.setRequest(customerRequest);
        attachment.setOriginalFileName(originalName.isBlank() ? "attachment" : originalName);
        attachment.setStoredFileName(storedName);
        attachment.setFilePath(target.toString());
        attachment.setMimeType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        attachment.setFileSize(file.getSize());
        return response(attachments.save(attachment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestAttachmentUploadResponse> getByRequest(Long requestId) {
        if (!requests.existsById(requestId)) throw new EntityNotFoundException("Request not found: " + requestId);
        return attachments.findByRequestId(requestId).stream().map(this::response).toList();
    }

    @Override
    public void delete(Long attachmentId) {
        RequestAttachment attachment = attachments.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found: " + attachmentId));
        Path storedPath = Path.of(attachment.getFilePath()).toAbsolutePath().normalize();
        if (!storedPath.startsWith(storageDirectory))
            throw new IllegalStateException("Attachment path is outside the configured storage directory");
        try {
            Files.deleteIfExists(storedPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete request attachment", e);
        }
        attachments.delete(attachment);
    }

    private RequestAttachmentUploadResponse response(RequestAttachment attachment) {
        return new RequestAttachmentUploadResponse(attachment.getId(), attachment.getOriginalFileName(),
                attachment.getMimeType(), attachment.getFileSize(), attachment.getCreatedAt());
    }
}
