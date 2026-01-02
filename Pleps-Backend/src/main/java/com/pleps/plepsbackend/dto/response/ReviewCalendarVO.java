package com.pleps.plepsbackend.dto.response;

import java.time.LocalDate;

/**
 * 复盘日历数据VO
 * 用于日历视图显示哪些日期有复盘
 */
public class ReviewCalendarVO {

    private LocalDate date;
    private boolean hasMood;
    private Integer mood;

    public ReviewCalendarVO() {}

    public ReviewCalendarVO(LocalDate date, boolean hasMood, Integer mood) {
        this.date = date;
        this.hasMood = hasMood;
        this.mood = mood;
    }

    // ==================== Getter/Setter ====================

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public boolean isHasMood() { return hasMood; }
    public void setHasMood(boolean hasMood) { this.hasMood = hasMood; }

    public Integer getMood() { return mood; }
    public void setMood(Integer mood) { this.mood = mood; }
}
