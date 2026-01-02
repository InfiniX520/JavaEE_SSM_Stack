package com.pleps.plepsbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户设置实体类
 * 对应数据库表: user_settings
 * 与users表一对一关系，user_id为主键
 */
@Entity
@Table(name = "user_settings")
public class UserSettings {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "dark_mode", columnDefinition = "TINYINT")
    private Boolean darkMode = false;

    @Column(name = "pomodoro_duration")
    private Integer pomodoroDuration = 25;

    @Column(name = "short_break")
    private Integer shortBreak = 5;

    @Column(name = "long_break")
    private Integer longBreak = 15;

    @Column(name = "white_noise", length = 20)
    private String whiteNoise = "none";

    @Column(name = "semester_start")
    private LocalDate semesterStart;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 自动设置创建时间
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // 自动更新修改时间
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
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
