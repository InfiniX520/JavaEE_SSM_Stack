package com.pleps.plepsbackend.dto.request;

import java.time.LocalDate;

/**
 * 用户设置请求DTO
 * 支持部分更新，所有字段都是可选的
 */
public class SettingsDTO {

    private Boolean darkMode;

    private Integer pomodoroDuration;

    private Integer shortBreak;

    private Integer longBreak;

    private String whiteNoise;

    private LocalDate semesterStart;

    // ==================== Getter/Setter ====================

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
}
