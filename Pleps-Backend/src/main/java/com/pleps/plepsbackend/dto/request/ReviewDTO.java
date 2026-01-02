package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 复盘请求DTO
 * 用于创建和更新复盘
 */
public class ReviewDTO {

    @NotNull(message = "复盘日期不能为空")
    private LocalDate reviewDate;

    private String keepContent;      // Keep - 保持做得好的

    private String problemContent;   // Problem - 遇到的问题

    private String tryContent;       // Try - 尝试改进的

    @Min(value = 1, message = "心情值最小为1")
    @Max(value = 5, message = "心情值最大为5")
    private Integer mood;            // 心情 1-5

    @Size(max = 500, message = "总结不能超过500字")
    private String summary;          // 今日总结

    public ReviewDTO() {}

    public ReviewDTO(LocalDate reviewDate, String keepContent, String problemContent,
                     String tryContent, Integer mood, String summary) {
        this.reviewDate = reviewDate;
        this.keepContent = keepContent;
        this.problemContent = problemContent;
        this.tryContent = tryContent;
        this.mood = mood;
        this.summary = summary;
    }

    // ==================== Getter/Setter ====================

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
}
