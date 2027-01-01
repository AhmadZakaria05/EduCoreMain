package com.devtiro.blog.service;

import com.devtiro.blog.dto.attachment.RequestAttachmentUploadRequest;
import com.devtiro.blog.dto.attachment.RequestAttachmentUploadResponse;

import java.util.List;

public interface RequestAttachmentService {
    RequestAttachmentUploadResponse upload(RequestAttachmentUploadRequest request);
    List<RequestAttachmentUploadResponse> getByRequest(Long requestId);
    void delete(Long attachmentId);
}
