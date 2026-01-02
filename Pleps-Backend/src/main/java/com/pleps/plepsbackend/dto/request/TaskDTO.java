package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

/**
 * 任务创建/更新请求DTO
 */
public class TaskDTO {

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "任务标题不能超过200字符")
    private String title;

    private String description;

    // 父任务ID（创建子任务时传）
    private Long parentId;

    // 优先级 0-3，3最高
    @Min(value = 0, message = "优先级最小为0")
    @Max(value = 3, message = "优先级最大为3")
    private Integer priority;

    // 四象限 1-4
    // 1=紧急重要 2=重要不紧急 3=紧急不重要 4=不紧急不重要
    @Min(value = 1, message = "四象限值最小为1")
    @Max(value = 4, message = "四象限值最大为4")
    private Integer quadrant;

    // 预估番茄数
    @Min(value = 1, message = "预估番茄数最小为1")
    private Integer estPomodoros;

    // 截止时间
    private LocalDateTime dueDate;

    // ==================== Getter/Setter ====================

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Integer getQuadrant() { return quadrant; }
    public void setQuadrant(Integer quadrant) { this.quadrant = quadrant; }

    public Integer getEstPomodoros() { return estPomodoros; }
    public void setEstPomodoros(Integer estPomodoros) { this.estPomodoros = estPomodoros; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
}
