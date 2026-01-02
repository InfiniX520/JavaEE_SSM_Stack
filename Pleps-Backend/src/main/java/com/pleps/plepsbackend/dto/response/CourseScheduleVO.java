package com.pleps.plepsbackend.dto.response;

import java.util.List;

/**
 * 课程时间安排响应VO
 */
public class CourseScheduleVO {

    private Long id;
    private Integer dayOfWeek;
    private Integer startSection;
    private Integer endSection;
    private String location;
    private List<Integer> weeks;

    public CourseScheduleVO() {}

    public CourseScheduleVO(Long id, Integer dayOfWeek, Integer startSection, 
                           Integer endSection, String location, List<Integer> weeks) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.startSection = startSection;
        this.endSection = endSection;
        this.location = location;
        this.weeks = weeks;
    }

    // Getter/Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
