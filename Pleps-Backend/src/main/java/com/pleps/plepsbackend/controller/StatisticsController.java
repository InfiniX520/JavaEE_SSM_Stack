package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.response.*;
import com.pleps.plepsbackend.service.StatisticsService;
import com.pleps.plepsbackend.security.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 统计控制器
 * 提供热力图、每日/周/月统计、总览数据接口
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final JwtUtil jwtUtil;

    public StatisticsController(StatisticsService statisticsService, JwtUtil jwtUtil) {
        this.statisticsService = statisticsService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 获取热力图数据
     * 返回指定年份每天的番茄钟统计（只返回有数据的日期）
     * @param year 年份，可选，默认当年
     */
    @GetMapping("/heatmap")
    public Result<List<HeatmapVO>> getHeatmap(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) Integer year) {
        Long userId = getUserIdFromToken(token);
        List<HeatmapVO> heatmap = statisticsService.getHeatmap(userId, year);
        return Result.success(heatmap);
    }

    /**
     * 获取每日统计
     * @param date 日期，可选，默认今天，格式: yyyy-MM-dd
     */
    @GetMapping("/daily")
    public Result<DailyStatsVO> getDailyStats(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String date) {
        Long userId = getUserIdFromToken(token);
        LocalDate localDate = null;
        if (date != null && !date.isEmpty()) {
            localDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        }
        DailyStatsVO stats = statisticsService.getDailyStats(userId, localDate);
        return Result.success(stats);
    }

    /**
     * 获取周统计
     * 使用ISO周（周一为一周开始）
     * @param year 年份，可选，默认当年
     * @param week 周次，可选，默认本周
     */
    @GetMapping("/weekly")
    public Result<WeeklyStatsVO> getWeeklyStats(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer week) {
        Long userId = getUserIdFromToken(token);
        WeeklyStatsVO stats = statisticsService.getWeeklyStats(userId, year, week);
        return Result.success(stats);
    }

    /**
     * 获取月统计
     * @param year 年份，可选，默认当年
     * @param month 月份，可选，默认本月
     */
    @GetMapping("/monthly")
    public Result<MonthlyStatsVO> getMonthlyStats(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        Long userId = getUserIdFromToken(token);
        MonthlyStatsVO stats = statisticsService.getMonthlyStats(userId, year, month);
        return Result.success(stats);
    }

    /**
     * 获取总览数据
     * 包含累计数据和连续天数统计
     */
    @GetMapping("/overview")
    public Result<OverviewVO> getOverview(
            @RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        OverviewVO overview = statisticsService.getOverview(userId);
        return Result.success(overview);
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(String token) {
        String jwt = token.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(jwt);
    }
}
