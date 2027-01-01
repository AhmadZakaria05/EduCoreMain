package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.setting.SystemSettingRequest;
import com.devtiro.blog.dto.setting.SystemSettingResponse;
import com.devtiro.blog.entity.SystemSetting;
import com.devtiro.blog.repository.SystemSettingRepository;
import com.devtiro.blog.service.SystemSettingService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SystemSettingServiceImpl implements SystemSettingService {
    private final SystemSettingRepository settings;
    private final ServiceMapper mapper;

    public SystemSettingServiceImpl(SystemSettingRepository settings, ServiceMapper mapper) {
        this.settings = settings;
        this.mapper = mapper;
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public SystemSettingResponse save(SystemSettingRequest request) {
        SystemSetting setting = settings.findById(request.settingKey()).orElseGet(SystemSetting::new);
        if (setting.getSettingKey() != null && !setting.isEditableByAdmin())
            throw new IllegalArgumentException("This setting cannot be edited by an administrator");
        setting.setSettingKey(request.settingKey());
        setting.setSettingValue(request.settingValue());
        setting.setEditableByAdmin(request.editableByAdmin());
        return mapper.setting(settings.save(setting));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional(readOnly = true)
    public SystemSettingResponse get(String key) {
        return settings.findById(key).map(mapper::setting)
                .orElseThrow(() -> new EntityNotFoundException("Setting not found: " + key));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional(readOnly = true)
    public List<SystemSettingResponse> getAll() {
        return settings.findAll().stream().map(mapper::setting).toList();
    }
}
