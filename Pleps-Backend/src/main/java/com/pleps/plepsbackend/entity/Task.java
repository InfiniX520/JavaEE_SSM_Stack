package com.pleps.plepsbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务实体类
 * 对应数据库表: tasks
 * 支持父子任务关系（通过parent_id自关联）
 */
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 10)
    @Enumerated(EnumType.STRING)
    private TaskStatus status = TaskStatus.TODO;

    @Column(columnDefinition = "TINYINT")
    private Integer priority = 0;

    @Column(columnDefinition = "TINYINT")
    private Integer quadrant;

    @Column(name = "est_pomodoros", columnDefinition = "TINYINT")
    private Integer estPomodoros = 1;

    @Column(name = "act_pomodoros", columnDefinition = "TINYINT")
    private Integer actPomodoros = 0;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(length = 10)
    @Enumerated(EnumType.STRING)
    private TaskSource source = TaskSource.MANUAL;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 子任务列表（一对多自关联）
    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Task> children = new ArrayList<>();


    // 任务状态枚举
    public enum TaskStatus {
        TODO, DOING, DONE
    }

    // 任务来源枚举
    public enum TaskSource {
        MANUAL, KPT
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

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

    public TaskSource getSource() { return source; }
    public void setSource(TaskSource source) { this.source = source; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Task> getChildren() { return children; }
    public void setChildren(List<Task> children) { this.children = children; }
}
