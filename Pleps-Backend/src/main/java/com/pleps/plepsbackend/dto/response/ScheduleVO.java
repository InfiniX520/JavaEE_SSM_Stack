package com.pleps.plepsbackend.dto.response;

import java.util.List;

/**
 * 日程视图响应VO
 * 用于课表展示，包含课程基本信息和时间安排
 */
public class ScheduleVO {

    private Long courseId;
    private String courseName;
    private String teacher;
    private String color;
    private Integer dayOfWeek;
    private Integer startSection;
    private Integer endSection;
    private String location;
    private List<Integer> weeks;

    public ScheduleVO() {}

    public ScheduleVO(Long courseId, String courseName, String teacher, String color,
                     Integer dayOfWeek, Integer startSection, Integer endSection,
                     String location, List<Integer> weeks) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.teacher = teacher;
        this.color = color;
        this.dayOfWeek = dayOfWeek;
        this.startSection = startSection;
        this.endSection = endSection;
        this.location = location;
        this.weeks = weeks;
    }

    // Getter/Setter
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getStartSection() { return startSection; }
    public void setStartSection(Integer startSection) { this.startSection = startSection; }

    public Integer getEndSection() { return endSection; }
    public void setEndSection(Integer endSection) { this.endSection = endSection; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public List<Integer> getWeeks() { return weeks; }
    public void setWeeks(List<Integer> weeks) { this.weeks = weeks; }
}
