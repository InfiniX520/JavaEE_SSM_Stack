package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.dto.response.*;
import com.pleps.plepsbackend.repository.KptReviewRepository;
import com.pleps.plepsbackend.repository.PomodoroRecordRepository;
import com.pleps.plepsbackend.repository.TaskRepository;
import com.pleps.plepsbackend.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final PomodoroRecordRepository pomodoroRecordRepository;
    private final TaskRepository taskRepository;
    private final KptReviewRepository kptReviewRepository;

    public StatisticsServiceImpl(PomodoroRecordRepository pomodoroRecordRepository,
                                  TaskRepository taskRepository,
                                  KptReviewRepository kptReviewRepository) {
        this.pomodoroRecordRepository = pomodoroRecordRepository;
        this.taskRepository = taskRepository;
        this.kptReviewRepository = kptReviewRepository;
    }

    @Override
    public List<HeatmapVO> getHeatmap(Long userId, Integer year) {
        // 默认当年
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        // 查询整年的数据
        LocalDateTime startDate = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime endDate = LocalDate.of(year + 1, 1, 1).atStartOfDay();

        List<Object[]> rawData = pomodoroRecordRepository.findHeatmapData(userId, startDate, endDate);

        List<HeatmapVO> result = new ArrayList<>();
        for (Object[] row : rawData) {
            HeatmapVO vo = new HeatmapVO();
            // row[0] 是 java.sql.Date
            if (row[0] instanceof Date) {
                vo.setDate(((Date) row[0]).toLocalDate());
            } else if (row[0] instanceof LocalDate) {
                vo.setDate((LocalDate) row[0]);
            }
            vo.setPomodoroCount(((Number) row[1]).intValue());
            // row[2] 是总秒数，转换为分钟
            vo.setFocusMinutes(((Number) row[2]).intValue() / 60);
            result.add(vo);
        }

        return result;
    }

    @Override
    public DailyStatsVO getDailyStats(Long userId, LocalDate date) {
        // 默认今天
        if (date == null) {
            date = LocalDate.now();
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        // 查询番茄钟数据
        Long completedPomodoros = pomodoroRecordRepository.countCompletedInRange(userId, startOfDay, endOfDay);
        Long interruptedPomodoros = pomodoroRecordRepository.countInterruptedInRange(userId, startOfDay, endOfDay);
        Long focusSeconds = pomodoroRecordRepository.sumFocusDurationInRange(userId, startOfDay, endOfDay);

        // 查询任务数据
        Long completedTasks = taskRepository.countCompletedInRange(userId, startOfDay, endOfDay);
        Long createdTasks = taskRepository.countCreatedInRange(userId, startOfDay, endOfDay);

        // 计算完成率
        double completionRate = 0.0;
        long totalPomodoros = completedPomodoros + interruptedPomodoros;
        if (totalPomodoros > 0) {
            completionRate = round((double) completedPomodoros / totalPomodoros * 100, 1);
        }

        DailyStatsVO vo = new DailyStatsVO();
        vo.setDate(date);
        vo.setFocusMinutes(focusSeconds.intValue() / 60);
        vo.setCompletedPomodoros(completedPomodoros.intValue());
        vo.setInterruptedPomodoros(interruptedPomodoros.intValue());
        vo.setCompletedTasks(completedTasks.intValue());
        vo.setCreatedTasks(createdTasks.intValue());
        vo.setCompletionRate(completionRate);

        return vo;
    }

    @Override
    public WeeklyStatsVO getWeeklyStats(Long userId, Integer year, Integer week) {
        LocalDate now = LocalDate.now();
        
        // 使用ISO周（周一为一周开始）
        WeekFields weekFields = WeekFields.ISO;
        
        // 默认当年当周
        if (year == null) {
            year = now.getYear();
        }
        if (week == null) {
            week = now.get(weekFields.weekOfWeekBasedYear());
        }

        // 计算周的开始和结束日期
        LocalDate startDate = LocalDate.of(year, 1, 1)
                .with(weekFields.weekOfWeekBasedYear(), week)
                .with(DayOfWeek.MONDAY);
        LocalDate endDate = startDate.plusDays(6);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        // 查询番茄钟数据
        Long completedPomodoros = pomodoroRecordRepository.countCompletedInRange(userId, startDateTime, endDateTime);
        Long interruptedPomodoros = pomodoroRecordRepository.countInterruptedInRange(userId, startDateTime, endDateTime);
        Long focusSeconds = pomodoroRecordRepository.sumFocusDurationInRange(userId, startDateTime, endDateTime);

        int totalPomodoros = completedPomodoros.intValue() + interruptedPomodoros.intValue();
        int focusMinutes = focusSeconds.intValue() / 60;

        // 计算日均专注时长（7天）
        double dailyAvgMinutes = round((double) focusMinutes / 7, 1);

        // 计算完成率
        double completionRate = 0.0;
        if (totalPomodoros > 0) {
            completionRate = round((double) completedPomodoros / totalPomodoros * 100, 1);
        }

        WeeklyStatsVO vo = new WeeklyStatsVO();
        vo.setYear(year);
        vo.setWeek(week);
        vo.setStartDate(startDate);
        vo.setEndDate(endDate);
        vo.setTotalFocusMinutes(focusMinutes);
        vo.setTotalPomodoros(totalPomodoros);
        vo.setCompletedPomodoros(completedPomodoros.intValue());
        vo.setInterruptedPomodoros(interruptedPomodoros.intValue());
        vo.setDailyAvgMinutes(dailyAvgMinutes);
        vo.setCompletionRate(completionRate);

        return vo;
    }

    @Override
    public MonthlyStatsVO getMonthlyStats(Long userId, Integer year, Integer month) {
        LocalDate now = LocalDate.now();
        
        // 默认当年当月
        if (year == null) {
            year = now.getYear();
        }
        if (month == null) {
            month = now.getMonthValue();
        }

        // 计算月的开始和结束日期
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        // 查询番茄钟数据
        Long completedPomodoros = pomodoroRecordRepository.countCompletedInRange(userId, startDateTime, endDateTime);
        Long interruptedPomodoros = pomodoroRecordRepository.countInterruptedInRange(userId, startDateTime, endDateTime);
        Long focusSeconds = pomodoroRecordRepository.sumFocusDurationInRange(userId, startDateTime, endDateTime);
        Long activeDays = pomodoroRecordRepository.countActiveDaysInRange(userId, startDateTime, endDateTime);

        int totalPomodoros = completedPomodoros.intValue() + interruptedPomodoros.intValue();
        int focusMinutes = focusSeconds.intValue() / 60;

        // 计算日均专注时长（基于活跃天数）
        double dailyAvgMinutes = 0.0;
        if (activeDays > 0) {
            dailyAvgMinutes = round((double) focusMinutes / activeDays, 1);
        }

        // 计算完成率
        double completionRate = 0.0;
        if (totalPomodoros > 0) {
            completionRate = round((double) completedPomodoros / totalPomodoros * 100, 1);
        }

        MonthlyStatsVO vo = new MonthlyStatsVO();
        vo.setYear(year);
        vo.setMonth(month);
        vo.setTotalFocusMinutes(focusMinutes);
        vo.setTotalPomodoros(totalPomodoros);
        vo.setCompletedPomodoros(completedPomodoros.intValue());
        vo.setInterruptedPomodoros(interruptedPomodoros.intValue());
        vo.setActiveDays(activeDays.intValue());
        vo.setDailyAvgMinutes(dailyAvgMinutes);
        vo.setCompletionRate(completionRate);

        return vo;
    }

    @Override
    public OverviewVO getOverview(Long userId) {
        // 番茄钟统计
        Long totalCompletedPomodoros = pomodoroRecordRepository.countAllCompleted(userId);
        Long totalPomodoros = pomodoroRecordRepository.countAll(userId);
        Long totalFocusSeconds = pomodoroRecordRepository.sumAllFocusDuration(userId);

        // 任务统计
        Long totalTasks = taskRepository.countAllMainTasks(userId);
        Long completedTasks = taskRepository.countCompletedMainTasks(userId);

        // 复盘统计
        Long totalReviews = kptReviewRepository.countByUserId(userId);

        // 计算连续天数
        int[] streaks = calculateStreaks(userId);
        int currentStreak = streaks[0];
        int longestStreak = streaks[1];

        // 计算完成率
        double taskCompletionRate = 0.0;
        if (totalTasks > 0) {
            taskCompletionRate = round((double) completedTasks / totalTasks * 100, 1);
        }

        double pomodoroCompletionRate = 0.0;
        if (totalPomodoros > 0) {
            pomodoroCompletionRate = round((double) totalCompletedPomodoros / totalPomodoros * 100, 1);
        }

        OverviewVO vo = new OverviewVO();
        vo.setTotalFocusMinutes(totalFocusSeconds.intValue() / 60);
        vo.setTotalPomodoros(totalCompletedPomodoros.intValue());
        vo.setTotalTasks(totalTasks.intValue());
        vo.setCompletedTasks(completedTasks.intValue());
        vo.setTotalReviews(totalReviews.intValue());
        vo.setCurrentStreak(currentStreak);
        vo.setLongestStreak(longestStreak);
        vo.setTaskCompletionRate(taskCompletionRate);
        vo.setPomodoroCompletionRate(pomodoroCompletionRate);

        return vo;
    }

    /**
     * 计算连续天数
     * @return [当前连续天数, 最长连续天数]
     */
    private int[] calculateStreaks(Long userId) {
        List<Date> activeDates = pomodoroRecordRepository.findAllActiveDates(userId);
        
        if (activeDates == null || activeDates.isEmpty()) {
            return new int[]{0, 0};
        }

        // 转换为LocalDate列表（已按日期倒序排列）
        List<LocalDate> dates = new ArrayList<>();
        for (Date date : activeDates) {
            dates.add(date.toLocalDate());
        }

        LocalDate today = LocalDate.now();
        int currentStreak = 0;
        int longestStreak = 0;
        int tempStreak = 0;

        // 计算当前连续天数（从今天或昨天开始）
        boolean countingCurrent = true;
        LocalDate expectedDate = today;
        
        // 如果今天没有记录，从昨天开始算
        if (dates.isEmpty() || !dates.get(0).equals(today)) {
            expectedDate = today.minusDays(1);
        }

        for (int i = 0; i < dates.size(); i++) {
            LocalDate date = dates.get(i);
            
            if (countingCurrent) {
                if (date.equals(expectedDate)) {
                    currentStreak++;
                    expectedDate = expectedDate.minusDays(1);
                } else if (date.isBefore(expectedDate)) {
                    // 连续中断
                    countingCurrent = false;
                }
            }
        }

        // 计算最长连续天数
        for (int i = 0; i < dates.size(); i++) {
            if (i == 0) {
                tempStreak = 1;
            } else {
                LocalDate prevDate = dates.get(i - 1);
                LocalDate currDate = dates.get(i);
                
                // 检查是否连续（前一天）
                if (prevDate.minusDays(1).equals(currDate)) {
                    tempStreak++;
                } else {
                    // 连续中断，更新最长记录
                    longestStreak = Math.max(longestStreak, tempStreak);
                    tempStreak = 1;
                }
            }
        }
        // 最后一次更新
        longestStreak = Math.max(longestStreak, tempStreak);

        return new int[]{currentStreak, longestStreak};
    }

    /**
     * 四舍五入保留指定小数位
     */
    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
