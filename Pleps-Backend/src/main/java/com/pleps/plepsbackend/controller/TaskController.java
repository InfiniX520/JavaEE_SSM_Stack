package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.TaskDTO;
import com.pleps.plepsbackend.dto.request.TaskStatusDTO;
import com.pleps.plepsbackend.dto.response.TaskVO;
import com.pleps.plepsbackend.service.TaskService;
import com.pleps.plepsbackend.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务管理控制器
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final JwtUtil jwtUtil;

    public TaskController(TaskService taskService, JwtUtil jwtUtil) {
        this.taskService = taskService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 获取任务列表
     * 支持筛选：status, priority, quadrant
     */
    @GetMapping
    public Result<List<TaskVO>> list(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) Integer quadrant) {
        Long userId = getUserIdFromToken(token);
        List<TaskVO> tasks = taskService.list(userId, status, priority, quadrant);
        return Result.success(tasks);
    }

    /**
     * 获取今日任务
     */
    @GetMapping("/today")
    public Result<List<TaskVO>> getTodayTasks(
            @RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        List<TaskVO> tasks = taskService.getTodayTasks(userId);
        return Result.success(tasks);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{id}")
    public Result<TaskVO> getById(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        TaskVO task = taskService.getById(userId, id);
        return Result.success(task);
    }


    /**
     * 创建任务
     */
    @PostMapping
    public Result<TaskVO> create(
            @RequestHeader("Authorization") String token,
            @RequestBody @Valid TaskDTO dto) {
        Long userId = getUserIdFromToken(token);
        TaskVO task = taskService.create(userId, dto);
        return Result.success(task);
    }

    /**
     * 更新任务
     */
    @PutMapping("/{id}")
    public Result<TaskVO> update(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody @Valid TaskDTO dto) {
        Long userId = getUserIdFromToken(token);
        TaskVO task = taskService.update(userId, id, dto);
        return Result.success(task);
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        taskService.delete(userId, id);
        return Result.success();
    }

    /**
     * 更新任务状态
     */
    @PutMapping("/{id}/status")
    public Result<TaskVO> updateStatus(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody @Valid TaskStatusDTO dto) {
        Long userId = getUserIdFromToken(token);
        TaskVO task = taskService.updateStatus(userId, id, dto.getStatus());
        return Result.success(task);
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(String token) {
        String jwt = token.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(jwt);
    }
}
