package com.pleps.plepsbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 番茄钟记录实体类
 * 对应数据库表: pomodoro_records
 */
@Entity
@Table(name = "pomodoro_records")
public class PomodoroRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Integer duration = 1500; // 默认25分钟

    @Column(name = "actual_duration")
    private Integer actualDuration = 0;

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private PomodoroStatus status = PomodoroStatus.RUNNING;

    @Column(name = "interrupt_reason", length = 50)
    private String interruptReason;

    @Column(length = 200)
    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 番茄钟状态枚举
    public enum PomodoroStatus {
        RUNNING, COMPLETED, INTERRUPTED
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Integer getActualDuration() { return actualDuration; }
    public void setActualDuration(Integer actualDuration) { this.actualDuration = actualDuration; }

    public PomodoroStatus getStatus() { return status; }
    public void setStatus(PomodoroStatus status) { this.status = status; }

    public String getInterruptReason() { return interruptReason; }
    public void setInterruptReason(String interruptReason) { this.interruptReason = interruptReason; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
