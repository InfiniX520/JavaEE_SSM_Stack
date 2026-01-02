package com.pleps.plepsbackend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 课程请求DTO
 */
public class CourseDTO {

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 100, message = "课程名称最长100字符")
    private String name;

    @Size(max = 50, message = "教师名称最长50字符")
    private String teacher;

    @Size(max = 50, message = "地点最长50字符")
    private String location;

    @Size(max = 7, message = "颜色格式错误")
    private String color;

    @NotBlank(message = "学期不能为空")
    @Size(max = 20, message = "学期最长20字符")
    private String term;

    private BigDecimal credit;

    // 课程时间安排列表
    @Valid
    private List<CourseScheduleDTO> schedules;

    // Getter/Setter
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

    public List<CourseScheduleDTO> getSchedules() { return schedules; }
    public void setSchedules(List<CourseScheduleDTO> schedules) { this.schedules = schedules; }
}
