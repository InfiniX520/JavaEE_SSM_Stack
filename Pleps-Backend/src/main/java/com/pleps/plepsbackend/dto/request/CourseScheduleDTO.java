package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 课程时间安排请求DTO
 */
public class CourseScheduleDTO {

    @NotNull(message = "星期不能为空")
    @Min(value = 1, message = "星期范围1-7")
    @Max(value = 7, message = "星期范围1-7")
    private Integer dayOfWeek;

    @NotNull(message = "开始节次不能为空")
    @Min(value = 1, message = "节次最小为1")
    private Integer startSection;

    @NotNull(message = "结束节次不能为空")
    private Integer endSection;

    private String location;

    // 周次，可以是列表[1,2,3]或字符串"1-16周(双)"
    private List<Integer> weeks;
    
    // 周次字符串格式，如"1-16周(双)"
    private String weeksStr;

    // Getter/Setter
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

    public String getWeeksStr() { return weeksStr; }
    public void setWeeksStr(String weeksStr) { this.weeksStr = weeksStr; }
}
