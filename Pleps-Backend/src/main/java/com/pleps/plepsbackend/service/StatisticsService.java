package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.response.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取热力图数据
     * 返回指定年份每天的番茄钟统计（只返回有数据的日期）
     * @param userId 用户ID
     * @param year 年份，为null时默认当年
     */
    List<HeatmapVO> getHeatmap(Long userId, Integer year);

    /**
     * 获取每日统计
     * @param userId 用户ID
     * @param date 日期，为null时默认今天
     */
    DailyStatsVO getDailyStats(Long userId, LocalDate date);

    /**
     * 获取周统计
     * 使用ISO周（周一为一周开始）
     * @param userId 用户ID
     * @param year 年份，为null时默认当年
     * @param week 周次，为null时默认本周
     */
    WeeklyStatsVO getWeeklyStats(Long userId, Integer year, Integer week);

    /**
     * 获取月统计
     * @param userId 用户ID
     * @param year 年份，为null时默认当年
     * @param month 月份，为null时默认本月
     */
    MonthlyStatsVO getMonthlyStats(Long userId, Integer year, Integer month);

    /**
     * 获取总览数据
     * 包含累计数据和连续天数统计
     * @param userId 用户ID
     */
    OverviewVO getOverview(Long userId);
}
