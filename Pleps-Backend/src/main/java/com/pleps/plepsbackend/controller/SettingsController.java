package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.SettingsDTO;
import com.pleps.plepsbackend.dto.response.SettingsVO;
import com.pleps.plepsbackend.service.SettingsService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 用户设置控制器
 */
@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /**
     * 获取当前用户设置
     */
    @GetMapping
    public Result<SettingsVO> getSettings(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        SettingsVO settings = settingsService.getSettings(userId);
        return Result.success(settings);
    }

    /**
     * 更新当前用户设置
     * 支持部分更新，只更新传入的非空字段
     */
    @PutMapping
    public Result<SettingsVO> updateSettings(
            Authentication authentication,
            @RequestBody SettingsDTO dto) {
        Long userId = Long.parseLong(authentication.getName());
        SettingsVO settings = settingsService.updateSettings(userId, dto);
        return Result.success(settings);
    }
}
