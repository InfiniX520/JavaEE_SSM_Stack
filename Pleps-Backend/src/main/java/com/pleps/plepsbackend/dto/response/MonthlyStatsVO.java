package com.pleps.plepsbackend.dto.response;

/**
 * 月统计VO
 */
public class MonthlyStatsVO {

    private Integer year;                 // 年份
    private Integer month;                // 月份
    private Integer totalFocusMinutes;    // 总专注时长(分钟)
    private Integer totalPomodoros;       // 总番茄数
    private Integer completedPomodoros;   // 完成番茄数
    private Integer interruptedPomodoros; // 中断番茄数
    private Integer activeDays;           // 活跃天数
    private Double dailyAvgMinutes;       // 日均专注时长(分钟)
    private Double completionRate;        // 完成率(%)

    public MonthlyStatsVO() {}

    public MonthlyStatsVO(Integer year, Integer month,
                          Integer totalFocusMinutes, Integer totalPomodoros,
                          Integer completedPomodoros, Integer interruptedPomodoros,
                          Integer activeDays, Double dailyAvgMinutes, Double completionRate) {
        this.year = year;
        this.month = month;
        this.totalFocusMinutes = totalFocusMinutes;
        this.totalPomodoros = totalPomodoros;
        this.completedPomodoros = completedPomodoros;
        this.interruptedPomodoros = interruptedPomodoros;
        this.activeDays = activeDays;
        this.dailyAvgMinutes = dailyAvgMinutes;
        this.completionRate = completionRate;
    }

    // ==================== Getter/Setter ====================

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public Integer getTotalFocusMinutes() { return totalFocusMinutes; }
    public void setTotalFocusMinutes(Integer totalFocusMinutes) { this.totalFocusMinutes = totalFocusMinutes; }

    public Integer getTotalPomodoros() { return totalPomodoros; }
    public void setTotalPomodoros(Integer totalPomodoros) { this.totalPomodoros = totalPomodoros; }

    public Integer getCompletedPomodoros() { return completedPomodoros; }
    public void setCompletedPomodoros(Integer completedPomodoros) { this.completedPomodoros = completedPomodoros; }

    public Integer getInterruptedPomodoros() { return interruptedPomodoros; }
    public void setInterruptedPomodoros(Integer interruptedPomodoros) { this.interruptedPomodoros = interruptedPomodoros; }

    public Integer getActiveDays() { return activeDays; }
    public void setActiveDays(Integer activeDays) { this.activeDays = activeDays; }

    public Double getDailyAvgMinutes() { return dailyAvgMinutes; }
    public void setDailyAvgMinutes(Double dailyAvgMinutes) { this.dailyAvgMinutes = dailyAvgMinutes; }

    public Double getCompletionRate() { return completionRate; }
    public void setCompletionRate(Double completionRate) { this.completionRate = completionRate; }
}
