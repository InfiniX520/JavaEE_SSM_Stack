package com.pleps.plepsbackend.controller;

import com.pleps.plepsbackend.common.Result;
import com.pleps.plepsbackend.dto.request.PomodoroStartDTO;
import com.pleps.plepsbackend.dto.request.PomodoroStopDTO;
import com.pleps.plepsbackend.dto.response.PomodoroRecordVO;
import com.pleps.plepsbackend.service.PomodoroService;
import com.pleps.plepsbackend.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 番茄钟控制器
 */
@RestController
@RequestMapping("/api/pomodoro")
public class PomodoroController {

    private final PomodoroService pomodoroService;
    private final JwtUtil jwtUtil;

    public PomodoroController(PomodoroService pomodoroService, JwtUtil jwtUtil) {
        this.pomodoroService = pomodoroService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 开始番茄钟
     */
    @PostMapping("/start")
    public Result<PomodoroRecordVO> start(
            @RequestHeader("Authorization") String token,
            @RequestBody(required = false) PomodoroStartDTO dto) {
        Long userId = getUserIdFromToken(token);
        if (dto == null) {
            dto = new PomodoroStartDTO();
        }
        PomodoroRecordVO record = pomodoroService.start(userId, dto);
        return Result.success(record);
    }

    /**
     * 暂停番茄钟
     */
    @PutMapping("/{id}/pause")
    public Result<PomodoroRecordVO> pause(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        PomodoroRecordVO record = pomodoroService.pause(userId, id);
        return Result.success(record);
    }

    /**
     * 继续番茄钟
     */
    @PutMapping("/{id}/resume")
    public Result<PomodoroRecordVO> resume(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        PomodoroRecordVO record = pomodoroService.resume(userId, id);
        return Result.success(record);
    }

    /**
     * 结束番茄钟（完成或中断）
     */
    @PutMapping("/{id}/stop")
    public Result<PomodoroRecordVO> stop(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @RequestBody @Valid PomodoroStopDTO dto) {
        Long userId = getUserIdFromToken(token);
        PomodoroRecordVO record = pomodoroService.stop(userId, id, dto);
        return Result.success(record);
    }

    /**
     * 获取今日番茄钟记录
     */
    @GetMapping("/today")
    public Result<List<PomodoroRecordVO>> getTodayRecords(
            @RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        List<PomodoroRecordVO> records = pomodoroService.getTodayRecords(userId);
        return Result.success(records);
    }

    /**
     * 获取历史记录（分页）
     */
    @GetMapping("/history")
    public Result<Page<PomodoroRecordVO>> getHistory(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = getUserIdFromToken(token);
        Page<PomodoroRecordVO> records = pomodoroService.getHistory(userId, page, size);
        return Result.success(records);
    }

    /**
     * 获取当前运行中的番茄钟
     */
    @GetMapping("/running")
    public Result<PomodoroRecordVO> getRunning(
            @RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        PomodoroRecordVO record = pomodoroService.getRunning(userId);
        return Result.success(record);
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(String token) {
        String jwt = token.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(jwt);
    }
}
