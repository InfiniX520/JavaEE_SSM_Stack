package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 复盘响应VO
 */
public class ReviewVO {

    private Long id;
    private Long userId;
    private LocalDate reviewDate;
    private String keepContent;
    private String problemContent;
    private String tryContent;
    private Integer mood;
    private String summary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ReviewVO() {}

    public ReviewVO(Long id, Long userId, LocalDate reviewDate,
                    String keepContent, String problemContent, String tryContent,
                    Integer mood, String summary,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.reviewDate = reviewDate;
        this.keepContent = keepContent;
        this.problemContent = problemContent;
        this.tryContent = tryContent;
        this.mood = mood;
        this.summary = summary;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
