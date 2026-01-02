package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.SettingsDTO;
import com.pleps.plepsbackend.dto.response.SettingsVO;
import com.pleps.plepsbackend.entity.UserSettings;
import com.pleps.plepsbackend.repository.UserSettingsRepository;
import com.pleps.plepsbackend.service.SettingsService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 用户设置服务实现类
 */
@Service
public class SettingsServiceImpl implements SettingsService {

    private final UserSettingsRepository userSettingsRepository;

    // 有效的白噪音类型
    private static final List<String> VALID_WHITE_NOISE_TYPES = Arrays.asList(
        "none", "rain", "guqin", "teahouse", "bamboo", "temple"
    );

    public SettingsServiceImpl(UserSettingsRepository userSettingsRepository) {
        this.userSettingsRepository = userSettingsRepository;
    }

    @Override
    public SettingsVO getSettings(Long userId) {
        // 查找用户设置，如果不存在则创建默认设置
        UserSettings settings = userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));
        
        return toVO(settings);
    }

    @Override
    public SettingsVO updateSettings(Long userId, SettingsDTO dto) {
        // 获取或创建设置
        UserSettings settings = userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSettings(userId));

        // 验证并更新字段（只更新非空字段）
        if (dto.getDarkMode() != null) {
            settings.setDarkMode(dto.getDarkMode());
        }

        if (dto.getPomodoroDuration() != null) {
            validatePomodoroDuration(dto.getPomodoroDuration());
            settings.setPomodoroDuration(dto.getPomodoroDuration());
        }

        if (dto.getShortBreak() != null) {
            validateShortBreak(dto.getShortBreak());
            settings.setShortBreak(dto.getShortBreak());
        }

        if (dto.getLongBreak() != null) {
            validateLongBreak(dto.getLongBreak());
            settings.setLongBreak(dto.getLongBreak());
        }

        if (dto.getWhiteNoise() != null) {
            validateWhiteNoise(dto.getWhiteNoise());
            settings.setWhiteNoise(dto.getWhiteNoise());
        }

        // semesterStart可以设置为null（清空）
        // 这里需要特殊处理：如果DTO中有这个字段（即使是null），也要更新
        // 但由于Java无法区分"未传"和"传了null"，这里简化处理：直接赋值
        settings.setSemesterStart(dto.getSemesterStart());

        settings = userSettingsRepository.save(settings);
        return toVO(settings);
    }

    @Override
    public void initSettings(Long userId) {
        // 检查是否已存在
        if (!userSettingsRepository.existsByUserId(userId)) {
            createDefaultSettings(userId);
        }
    }

    /**
     * 创建默认设置
     */
    private UserSettings createDefaultSettings(Long userId) {
        UserSettings settings = new UserSettings();
        settings.setUserId(userId);
        settings.setDarkMode(false);
        settings.setPomodoroDuration(25);
        settings.setShortBreak(5);
        settings.setLongBreak(15);
        settings.setWhiteNoise("none");
        settings.setSemesterStart(null);
        return userSettingsRepository.save(settings);
    }

    /**
     * 验证番茄钟时长（1-60分钟）
     */
    private void validatePomodoroDuration(Integer duration) {
        if (duration < 1 || duration > 60) {
            throw new BusinessException("番茄钟时长必须在1-60分钟之间");
        }
    }

    /**
     * 验证短休息时长（1-30分钟）
     */
    private void validateShortBreak(Integer duration) {
        if (duration < 1 || duration > 30) {
            throw new BusinessException("短休息时长必须在1-30分钟之间");
        }
    }

    /**
     * 验证长休息时长（1-60分钟）
     */
    private void validateLongBreak(Integer duration) {
        if (duration < 1 || duration > 60) {
            throw new BusinessException("长休息时长必须在1-60分钟之间");
        }
    }

    /**
     * 验证白噪音类型
     */
    private void validateWhiteNoise(String whiteNoise) {
        if (!VALID_WHITE_NOISE_TYPES.contains(whiteNoise)) {
            throw new BusinessException("无效的白噪音类型");
        }
    }

    /**
     * Entity转VO
     */
    private SettingsVO toVO(UserSettings settings) {
        return new SettingsVO(
            settings.getUserId(),
            settings.getDarkMode(),
            settings.getPomodoroDuration(),
            settings.getShortBreak(),
            settings.getLongBreak(),
            settings.getWhiteNoise(),
            settings.getSemesterStart(),
            settings.getCreatedAt(),
            settings.getUpdatedAt()
        );
    }
}
