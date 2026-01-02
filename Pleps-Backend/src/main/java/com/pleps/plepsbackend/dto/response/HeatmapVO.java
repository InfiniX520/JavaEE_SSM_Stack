package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;

/**
 * 热力图数据VO
 * 用于前端渲染类似GitHub贡献图的热力图
 */
public class HeatmapVO {

    private LocalDate date;           // 日期
    private Integer pomodoroCount;    // 番茄数
    private Integer focusMinutes;     // 专注分钟数

    public HeatmapVO() {}

    public HeatmapVO(LocalDate date, Integer pomodoroCount, Integer focusMinutes) {
        this.date = date;
        this.pomodoroCount = pomodoroCount;
        this.focusMinutes = focusMinutes;
    }

    // ==================== Getter/Setter ====================

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Integer getPomodoroCount() { return pomodoroCount; }
    public void setPomodoroCount(Integer pomodoroCount) { this.pomodoroCount = pomodoroCount; }

    public Integer getFocusMinutes() { return focusMinutes; }
    public void setFocusMinutes(Integer focusMinutes) { this.focusMinutes = focusMinutes; }
}
