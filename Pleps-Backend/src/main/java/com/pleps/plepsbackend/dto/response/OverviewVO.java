package com.pleps.plepsbackend.dto.response;

/**
 * 总览数据VO
 */
public class OverviewVO {

    private Integer totalFocusMinutes;       // 累计专注时长(分钟)
    private Integer totalPomodoros;          // 累计番茄数
    private Integer totalTasks;              // 累计任务数
    private Integer completedTasks;          // 已完成任务数
    private Integer totalReviews;            // 累计复盘数
    private Integer currentStreak;           // 当前连续天数
    private Integer longestStreak;           // 最长连续天数
    private Double taskCompletionRate;       // 任务完成率(%)
    private Double pomodoroCompletionRate;   // 番茄完成率(%)

    public OverviewVO() {}

    public OverviewVO(Integer totalFocusMinutes, Integer totalPomodoros,
                      Integer totalTasks, Integer completedTasks, Integer totalReviews,
                      Integer currentStreak, Integer longestStreak,
                      Double taskCompletionRate, Double pomodoroCompletionRate) {
        this.totalFocusMinutes = totalFocusMinutes;
        this.totalPomodoros = totalPomodoros;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.totalReviews = totalReviews;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.taskCompletionRate = taskCompletionRate;
        this.pomodoroCompletionRate = pomodoroCompletionRate;
    }

    // ==================== Getter/Setter ====================

    public Integer getTotalFocusMinutes() { return totalFocusMinutes; }
    public void setTotalFocusMinutes(Integer totalFocusMinutes) { this.totalFocusMinutes = totalFocusMinutes; }

    public Integer getTotalPomodoros() { return totalPomodoros; }
    public void setTotalPomodoros(Integer totalPomodoros) { this.totalPomodoros = totalPomodoros; }

    public Integer getTotalTasks() { return totalTasks; }
    public void setTotalTasks(Integer totalTasks) { this.totalTasks = totalTasks; }

    public Integer getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(Integer completedTasks) { this.completedTasks = completedTasks; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public Integer getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(Integer currentStreak) { this.currentStreak = currentStreak; }

    public Integer getLongestStreak() { return longestStreak; }
    public void setLongestStreak(Integer longestStreak) { this.longestStreak = longestStreak; }

    public Double getTaskCompletionRate() { return taskCompletionRate; }
    public void setTaskCompletionRate(Double taskCompletionRate) { this.taskCompletionRate = taskCompletionRate; }

    public Double getPomodoroCompletionRate() { return pomodoroCompletionRate; }
    public void setPomodoroCompletionRate(Double pomodoroCompletionRate) { this.pomodoroCompletionRate = pomodoroCompletionRate; }
}
