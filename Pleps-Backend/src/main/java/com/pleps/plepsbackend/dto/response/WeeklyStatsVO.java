package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;

/**
 * 周统计VO
 */
public class WeeklyStatsVO {

    private Integer year;                 // 年份
    private Integer week;                 // 周次
    private LocalDate startDate;          // 周开始日期
    private LocalDate endDate;            // 周结束日期
    private Integer totalFocusMinutes;    // 总专注时长(分钟)
    private Integer totalPomodoros;       // 总番茄数
    private Integer completedPomodoros;   // 完成番茄数
    private Integer interruptedPomodoros; // 中断番茄数
    private Double dailyAvgMinutes;       // 日均专注时长(分钟)
    private Double completionRate;        // 完成率(%)

    public WeeklyStatsVO() {}

    public WeeklyStatsVO(Integer year, Integer week, LocalDate startDate, LocalDate endDate,
                         Integer totalFocusMinutes, Integer totalPomodoros,
                         Integer completedPomodoros, Integer interruptedPomodoros,
                         Double dailyAvgMinutes, Double completionRate) {
        this.year = year;
        this.week = week;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalFocusMinutes = totalFocusMinutes;
        this.totalPomodoros = totalPomodoros;
        this.completedPomodoros = completedPomodoros;
        this.interruptedPomodoros = interruptedPomodoros;
        this.dailyAvgMinutes = dailyAvgMinutes;
        this.completionRate = completionRate;
    }

    // ==================== Getter/Setter ====================

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getWeek() { return week; }
    public void setWeek(Integer week) { this.week = week; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getTotalFocusMinutes() { return totalFocusMinutes; }
    public void setTotalFocusMinutes(Integer totalFocusMinutes) { this.totalFocusMinutes = totalFocusMinutes; }

    public Integer getTotalPomodoros() { return totalPomodoros; }
    public void setTotalPomodoros(Integer totalPomodoros) { this.totalPomodoros = totalPomodoros; }

    public Integer getCompletedPomodoros() { return completedPomodoros; }
    public void setCompletedPomodoros(Integer completedPomodoros) { this.completedPomodoros = completedPomodoros; }

    public Integer getInterruptedPomodoros() { return interruptedPomodoros; }
    public void setInterruptedPomodoros(Integer interruptedPomodoros) { this.interruptedPomodoros = interruptedPomodoros; }

    public Double getDailyAvgMinutes() { return dailyAvgMinutes; }
    public void setDailyAvgMinutes(Double dailyAvgMinutes) { this.dailyAvgMinutes = dailyAvgMinutes; }

    public Double getCompletionRate() { return completionRate; }
    public void setCompletionRate(Double completionRate) { this.completionRate = completionRate; }
}
