package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;

/**
 * 每日统计VO
 */
public class DailyStatsVO {

    private LocalDate date;               // 日期
    private Integer focusMinutes;         // 专注时长(分钟)
    private Integer completedPomodoros;   // 完成番茄数
    private Integer interruptedPomodoros; // 中断番茄数
    private Integer completedTasks;       // 完成任务数
    private Integer createdTasks;         // 创建任务数
    private Double completionRate;        // 完成率(%)

    public DailyStatsVO() {}

    public DailyStatsVO(LocalDate date, Integer focusMinutes,
                        Integer completedPomodoros, Integer interruptedPomodoros,
                        Integer completedTasks, Integer createdTasks,
                        Double completionRate) {
        this.date = date;
        this.focusMinutes = focusMinutes;
        this.completedPomodoros = completedPomodoros;
        this.interruptedPomodoros = interruptedPomodoros;
        this.completedTasks = completedTasks;
        this.createdTasks = createdTasks;
        this.completionRate = completionRate;
    }

    // ==================== Getter/Setter ====================

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Integer getFocusMinutes() { return focusMinutes; }
    public void setFocusMinutes(Integer focusMinutes) { this.focusMinutes = focusMinutes; }

    public Integer getCompletedPomodoros() { return completedPomodoros; }
    public void setCompletedPomodoros(Integer completedPomodoros) { this.completedPomodoros = completedPomodoros; }

    public Integer getInterruptedPomodoros() { return interruptedPomodoros; }
    public void setInterruptedPomodoros(Integer interruptedPomodoros) { this.interruptedPomodoros = interruptedPomodoros; }

    public Integer getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(Integer completedTasks) { this.completedTasks = completedTasks; }

    public Integer getCreatedTasks() { return createdTasks; }
    public void setCreatedTasks(Integer createdTasks) { this.createdTasks = createdTasks; }

    public Double getCompletionRate() { return completionRate; }
    public void setCompletionRate(Double completionRate) { this.completionRate = completionRate; }
}
