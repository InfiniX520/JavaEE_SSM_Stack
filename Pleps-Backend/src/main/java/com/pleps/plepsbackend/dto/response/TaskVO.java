package com.pleps.plepsbackend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务响应VO
 * 支持子任务递归展示
 */
public class TaskVO {

    private Long id;
    private String title;
    private String description;
    private String status;
    private Integer priority;
    private Integer quadrant;
    private Integer estPomodoros;
    private Integer actPomodoros;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private String source;
    private Long parentId;
    private List<TaskVO> children;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 无参构造
    public TaskVO() {}

    // 全参构造
    public TaskVO(Long id, String title, String description, String status,
                  Integer priority, Integer quadrant, Integer estPomodoros,
                  Integer actPomodoros, LocalDateTime dueDate, LocalDateTime completedAt,
                  String source, Long parentId, List<TaskVO> children,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.quadrant = quadrant;
        this.estPomodoros = estPomodoros;
        this.actPomodoros = actPomodoros;
        this.dueDate = dueDate;
        this.completedAt = completedAt;
        this.source = source;
        this.parentId = parentId;
        this.children = children;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Integer getQuadrant() { return quadrant; }
    public void setQuadrant(Integer quadrant) { this.quadrant = quadrant; }

    public Integer getEstPomodoros() { return estPomodoros; }
    public void setEstPomodoros(Integer estPomodoros) { this.estPomodoros = estPomodoros; }

    public Integer getActPomodoros() { return actPomodoros; }
    public void setActPomodoros(Integer actPomodoros) { this.actPomodoros = actPomodoros; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public List<TaskVO> getChildren() { return children; }
    public void setChildren(List<TaskVO> children) { this.children = children; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
