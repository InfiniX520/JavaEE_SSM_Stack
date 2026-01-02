package com.pleps.plepsbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * KPT复盘实体类
 * 对应数据库表: kpt_reviews
 * KPT: Keep(保持) - Problem(问题) - Try(尝试)
 * 唯一约束: 每个用户每天只能有一条复盘记录
 */
@Entity
@Table(name = "kpt_reviews", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "review_date"}))
public class KptReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "review_date", nullable = false)
    private LocalDate reviewDate;

    @Column(name = "keep_content", columnDefinition = "TEXT")
    private String keepContent;

    @Column(name = "problem_content", columnDefinition = "TEXT")
    private String problemContent;

    @Column(name = "try_content", columnDefinition = "TEXT")
    private String tryContent;

    @Column(columnDefinition = "TINYINT")
    private Integer mood;

    @Column(length = 500)
    private String summary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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

    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }

    public String getKeepContent() { return keepContent; }
    public void setKeepContent(String keepContent) { this.keepContent = keepContent; }

    public String getProblemContent() { return problemContent; }
    public void setProblemContent(String problemContent) { this.problemContent = problemContent; }

    public String getTryContent() { return tryContent; }
    public void setTryContent(String tryContent) { this.tryContent = tryContent; }

    public Integer getMood() { return mood; }
    public void setMood(Integer mood) { this.mood = mood; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
