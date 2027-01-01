package com.devtiro.blog.controller;

import com.devtiro.blog.dto.attachment.RequestAttachmentUploadRequest;
import com.devtiro.blog.dto.attachment.RequestAttachmentUploadResponse;
import com.devtiro.blog.service.RequestAttachmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/attachments")
public class RequestAttachmentController {
    private final RequestAttachmentService attachments;

    public RequestAttachmentController(RequestAttachmentService attachments) {
        this.attachments = attachments;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RequestAttachmentUploadResponse> upload(
            @Valid @ModelAttribute RequestAttachmentUploadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attachments.upload(request));
    }

    @GetMapping("/requests/{requestId}")
    public List<RequestAttachmentUploadResponse> getByRequest(@PathVariable Long requestId) {
        return attachments.getByRequest(requestId);
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> delete(@PathVariable Long attachmentId) {
        attachments.delete(attachmentId);
        return ResponseEntity.noContent().build();
    }
}
