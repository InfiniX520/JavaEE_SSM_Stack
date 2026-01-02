package com.pleps.plepsbackend.dto.request;

/**
 * 开始番茄钟请求DTO
 */
public class PomodoroStartDTO {

    private Long taskId;        // 关联任务ID（可选）
    private Integer duration;   // 计划时长（秒，可选，默认1500）

    public PomodoroStartDTO() {}

    public PomodoroStartDTO(Long taskId, Integer duration) {
        this.taskId = taskId;
        this.duration = duration;
    }

    // ==================== Getter/Setter ====================

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
}
