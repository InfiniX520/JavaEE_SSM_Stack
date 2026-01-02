package com.pleps.plepsbackend.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程响应VO
 */
public class CourseVO {

    private Long id;
    private String name;
    private String teacher;
    private String location;
    private String color;
    private String term;
    private BigDecimal credit;
    private List<CourseScheduleVO> schedules;

    public CourseVO() {}

    public CourseVO(Long id, String name, String teacher, String location, 
                   String color, String term, BigDecimal credit, 
                   List<CourseScheduleVO> schedules) {
        this.id = id;
        this.name = name;
        this.teacher = teacher;
        this.location = location;
        this.color = color;
        this.term = term;
        this.credit = credit;
        this.schedules = schedules;
    }

    // Getter/Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }

    public List<CourseScheduleVO> getSchedules() { return schedules; }
    public void setSchedules(List<CourseScheduleVO> schedules) { this.schedules = schedules; }
}
