package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.CourseDTO;
import com.pleps.plepsbackend.dto.response.CourseImportResultVO;
import com.pleps.plepsbackend.dto.response.CourseVO;
import com.pleps.plepsbackend.dto.response.ScheduleVO;
import com.pleps.plepsbackend.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 课程控制器
 * 处理课程的增删改查和日程查询
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * 获取课程列表
     * GET /api/courses
     * GET /api/courses?term=2024-Fall
     */
    @GetMapping
    public Result<List<CourseVO>> list(
            Authentication authentication,
            @RequestParam(required = false) String term) {
        Long userId = (Long) authentication.getPrincipal();
        List<CourseVO> courses;
        if (term != null && !term.isEmpty()) {
            courses = courseService.listByUserAndTerm(userId, term);
        } else {
            courses = courseService.listByUser(userId);
        }
        return Result.success(courses);
    }

    /**
     * 获取课程详情
     * GET /api/courses/{id}
     */
    @GetMapping("/{id}")
    public Result<CourseVO> getById(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        CourseVO course = courseService.getById(userId, id);
        return Result.success(course);
    }

    /**
     * 创建课程
     * POST /api/courses
     */
    @PostMapping
    public Result<CourseVO> create(
            Authentication authentication,
            @RequestBody @Valid CourseDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        CourseVO course = courseService.create(userId, dto);
        return Result.success(course);
    }

    /**
     * 更新课程
     * PUT /api/courses/{id}
     */
    @PutMapping("/{id}")
    public Result<CourseVO> update(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody @Valid CourseDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        CourseVO course = courseService.update(userId, id, dto);
        return Result.success(course);
    }

    /**
     * 删除课程
     * DELETE /api/courses/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        courseService.delete(userId, id);
        return Result.success();
    }

    /**
     * 获取周课表
     * GET /api/courses/schedule?term=2024-Fall&week=1
     */
    @GetMapping("/schedule")
    public Result<List<ScheduleVO>> getSchedule(
            Authentication authentication,
            @RequestParam String term,
            @RequestParam Integer week,
            @RequestParam(required = false) Integer dayOfWeek) {
        Long userId = (Long) authentication.getPrincipal();
        List<ScheduleVO> schedules;
        if (dayOfWeek != null) {
            schedules = courseService.getDaySchedule(userId, term, week, dayOfWeek);
        } else {
            schedules = courseService.getWeekSchedule(userId, term, week);
        }
        return Result.success(schedules);
    }

    /**
     * 导入Excel课表
     * POST /api/courses/import
     */
    @PostMapping("/import")
    public Result<CourseImportResultVO> importCourses(
            Authentication authentication,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "term", required = false) String term) {
        
        // 验证文件
        if (file.isEmpty()) {
            throw new BusinessException(400, "请选择要导入的文件");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.toLowerCase().endsWith(".xlsx") && 
                                 !filename.toLowerCase().endsWith(".xls"))) {
            throw new BusinessException(400, "仅支持xls/xlsx格式文件");
        }
        
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException(400, "文件大小不能超过5MB");
        }
        
        Long userId = (Long) authentication.getPrincipal();
        CourseImportResultVO result = courseService.importFromExcel(userId, file, term);
        return Result.success(result);
    }
}
