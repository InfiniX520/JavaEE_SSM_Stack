package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.ReviewDTO;
import com.pleps.plepsbackend.dto.request.TryToTaskDTO;
import com.pleps.plepsbackend.dto.response.ReviewCalendarVO;
import com.pleps.plepsbackend.dto.response.ReviewVO;
import com.pleps.plepsbackend.dto.response.TaskVO;
import com.pleps.plepsbackend.service.ReviewService;
import com.pleps.plepsbackend.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 复盘控制器
 * KPT复盘功能：Keep(保持) - Problem(问题) - Try(尝试)
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtUtil jwtUtil;

    public ReviewController(ReviewService reviewService, JwtUtil jwtUtil) {
        this.reviewService = reviewService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 获取复盘列表（分页）
     */
    @GetMapping
    public Result<Page<ReviewVO>> list(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = getUserIdFromToken(token);
        Page<ReviewVO> reviews = reviewService.list(userId, page, size);
        return Result.success(reviews);
    }

    /**
     * 创建复盘
     */
    @PostMapping
    public Result<ReviewVO> create(
            @RequestHeader("Authorization") String token,
            @RequestBody @Valid ReviewDTO dto) {
        Long userId = getUserIdFromToken(token);
        ReviewVO review = reviewService.create(userId, dto);
        return Result.success(review);
    }

    /**
     * 更新复盘
     */
    @PutMapping("/{id}")
    public Result<ReviewVO> update(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody @Valid ReviewDTO dto) {
        Long userId = getUserIdFromToken(token);
        ReviewVO review = reviewService.update(userId, id, dto);
        return Result.success(review);
    }

    /**
     * 获取复盘详情
     */
    @GetMapping("/{id}")
    public Result<ReviewVO> getById(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        ReviewVO review = reviewService.getById(userId, id);
        return Result.success(review);
    }

    /**
     * 按日期获取复盘
     * 日期格式: yyyy-MM-dd
     */
    @GetMapping("/date/{date}")
    public Result<ReviewVO> getByDate(
            @RequestHeader("Authorization") String token,
            @PathVariable String date) {
        Long userId = getUserIdFromToken(token);
        LocalDate reviewDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        ReviewVO review = reviewService.getByDate(userId, reviewDate);
        return Result.success(review);
    }

    /**
     * 获取日历数据
     * 返回指定月份中有复盘记录的日期列表
     */
    @GetMapping("/calendar")
    public Result<List<ReviewCalendarVO>> getCalendar(
            @RequestHeader("Authorization") String token,
            @RequestParam int year,
            @RequestParam int month) {
        Long userId = getUserIdFromToken(token);
        List<ReviewCalendarVO> calendar = reviewService.getCalendar(userId, year, month);
        return Result.success(calendar);
    }

    /**
     * 将Try项转为任务
     */
    @PostMapping("/{id}/to-task")
    public Result<TaskVO> convertToTask(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody @Valid TryToTaskDTO dto) {
        Long userId = getUserIdFromToken(token);
        TaskVO task = reviewService.convertToTask(userId, id, dto);
        return Result.success(task);
    }

    /**
     * 删除复盘
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        reviewService.delete(userId, id);
        return Result.success();
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(String token) {
        String jwt = token.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(jwt);
    }
}
