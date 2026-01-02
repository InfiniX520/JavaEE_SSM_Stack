package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.SettingsDTO;
import com.pleps.plepsbackend.dto.response.SettingsVO;

/**
 * 用户设置服务接口
 */
public interface SettingsService {

    /**
     * 获取用户设置
     * 如果不存在则自动创建默认设置
     * @param userId 用户ID
     * @return 用户设置
     */
    SettingsVO getSettings(Long userId);

    /**
     * 更新用户设置
     * 支持部分更新，只更新传入的非空字段
     * @param userId 用户ID
     * @param dto 设置数据
     * @return 更新后的设置
     */
    SettingsVO updateSettings(Long userId, SettingsDTO dto);

    /**
     * 初始化用户设置
     * 用户注册时调用，创建默认设置
     * @param userId 用户ID
     */
    void initSettings(Long userId);
}
