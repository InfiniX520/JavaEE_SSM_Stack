package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户设置响应VO
 */
public class SettingsVO {

    private Long userId;
    private Boolean darkMode;
    private Integer pomodoroDuration;
    private Integer shortBreak;
    private Integer longBreak;
    private String whiteNoise;
    private LocalDate semesterStart;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 无参构造
    public SettingsVO() {}

    // 全参构造
    public SettingsVO(Long userId, Boolean darkMode, Integer pomodoroDuration,
                      Integer shortBreak, Integer longBreak, String whiteNoise,
                      LocalDate semesterStart, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.darkMode = darkMode;
        this.pomodoroDuration = pomodoroDuration;
        this.shortBreak = shortBreak;
        this.longBreak = longBreak;
        this.whiteNoise = whiteNoise;
        this.semesterStart = semesterStart;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ==================== Getter/Setter ====================

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Boolean getDarkMode() { return darkMode; }
    public void setDarkMode(Boolean darkMode) { this.darkMode = darkMode; }

    public Integer getPomodoroDuration() { return pomodoroDuration; }
    public void setPomodoroDuration(Integer pomodoroDuration) { this.pomodoroDuration = pomodoroDuration; }

    public Integer getShortBreak() { return shortBreak; }
    public void setShortBreak(Integer shortBreak) { this.shortBreak = shortBreak; }

    public Integer getLongBreak() { return longBreak; }
    public void setLongBreak(Integer longBreak) { this.longBreak = longBreak; }

    public String getWhiteNoise() { return whiteNoise; }
    public void setWhiteNoise(String whiteNoise) { this.whiteNoise = whiteNoise; }

    public LocalDate getSemesterStart() { return semesterStart; }
    public void setSemesterStart(LocalDate semesterStart) { this.semesterStart = semesterStart; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
