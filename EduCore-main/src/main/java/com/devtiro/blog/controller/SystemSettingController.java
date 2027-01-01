package com.devtiro.blog.controller;

import com.devtiro.blog.dto.setting.SystemSettingRequest;
import com.devtiro.blog.dto.setting.SystemSettingResponse;
import com.devtiro.blog.service.SystemSettingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/settings")
public class SystemSettingController {
    private final SystemSettingService settings;

    public SystemSettingController(SystemSettingService settings) {
        this.settings = settings;
    }

    @GetMapping
    public List<SystemSettingResponse> getAll() {
        return settings.getAll();
    }

    @GetMapping("/{key}")
    public SystemSettingResponse get(@PathVariable String key) {
        return settings.get(key);
    }

    @PutMapping
    public SystemSettingResponse save(@Valid @RequestBody SystemSettingRequest request) {
        return settings.save(request);
    }
}
