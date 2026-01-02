package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Try转任务请求DTO
 * 将复盘中的Try项转化为任务
 */
public class TryToTaskDTO {

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "任务标题不能超过200字")
    private String title;

    private String description;

    private Integer priority;        // 优先级 0-3

    private Integer quadrant;        // 四象限 1-4

    private Integer estPomodoros;    // 预估番茄数

    private LocalDateTime dueDate;   // 截止日期

    public TryToTaskDTO() {}

    public TryToTaskDTO(String title, String description, Integer priority,
                        Integer quadrant, Integer estPomodoros, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.quadrant = quadrant;
        this.estPomodoros = estPomodoros;
        this.dueDate = dueDate;
    }

    // ==================== Getter/Setter ====================

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Integer getQuadrant() { return quadrant; }
    public void setQuadrant(Integer quadrant) { this.quadrant = quadrant; }

    public Integer getEstPomodoros() { return estPomodoros; }
    public void setEstPomodoros(Integer estPomodoros) { this.estPomodoros = estPomodoros; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
}
