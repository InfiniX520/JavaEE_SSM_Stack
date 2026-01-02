package com.pleps.plepsbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 课程时间安排实体类
 * 对应数据库表: course_schedules
 */
@Entity
@Table(name = "course_schedules")
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "day_of_week", nullable = false, columnDefinition = "TINYINT")
    private Integer dayOfWeek;  // 1-7, 1=周一

    @Column(name = "start_section", nullable = false, columnDefinition = "TINYINT")
    private Integer startSection;

    @Column(name = "end_section", nullable = false, columnDefinition = "TINYINT")
    private Integer endSection;

    @Column(length = 50)
    private String location;

    // weeks存储为JSON字符串，如 "[1,2,3,4,5]"
    @Column(columnDefinition = "JSON", nullable = false)
    private String weeks;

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

    // Getter/Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getStartSection() { return startSection; }
    public void setStartSection(Integer startSection) { this.startSection = startSection; }

    public Integer getEndSection() { return endSection; }
    public void setEndSection(Integer endSection) { this.endSection = endSection; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getWeeks() { return weeks; }
    public void setWeeks(String weeks) { this.weeks = weeks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
