package com.devtiro.blog.service;

import com.devtiro.blog.dto.setting.SystemSettingRequest;
import com.devtiro.blog.dto.setting.SystemSettingResponse;

import java.util.List;

public interface SystemSettingService {
    SystemSettingResponse save(SystemSettingRequest request);
    SystemSettingResponse get(String key);
    List<SystemSettingResponse> getAll();
}
