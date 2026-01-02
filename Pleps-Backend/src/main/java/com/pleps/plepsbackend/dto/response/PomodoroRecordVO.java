package com.pleps.plepsbackend.dto.response;

import java.time.LocalDateTime;

/**
 * 番茄钟记录响应VO
 */
public class PomodoroRecordVO {

    private Long id;
    private Long taskId;
    private String taskTitle;       // 关联任务标题
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;       // 计划时长（秒）
    private Integer actualDuration; // 实际时长（秒）
    private String status;
    private String interruptReason;
    private String note;
    private LocalDateTime createdAt;

    public PomodoroRecordVO() {}

    public PomodoroRecordVO(Long id, Long taskId, String taskTitle, 
                           LocalDateTime startTime, LocalDateTime endTime,
                           Integer duration, Integer actualDuration,
                           String status, String interruptReason, String note,
                           LocalDateTime createdAt) {
        this.id = id;
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.actualDuration = actualDuration;
        this.status = status;
        this.interruptReason = interruptReason;
        this.note = note;
        this.createdAt = createdAt;
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Integer getActualDuration() { return actualDuration; }
    public void setActualDuration(Integer actualDuration) { this.actualDuration = actualDuration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInterruptReason() { return interruptReason; }
    public void setInterruptReason(String interruptReason) { this.interruptReason = interruptReason; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
