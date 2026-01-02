package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.TaskDTO;
import com.pleps.plepsbackend.dto.response.TaskVO;

import java.util.List;

/**
 * 任务服务接口
 */
public interface TaskService {

    /**
     * 创建任务
     */
    TaskVO create(Long userId, TaskDTO dto);

    /**
     * 更新任务
     */
    TaskVO update(Long userId, Long taskId, TaskDTO dto);

    /**
     * 删除任务（级联删除子任务）
     */
    void delete(Long userId, Long taskId);

    /**
     * 获取任务详情（含子任务）
     */
    TaskVO getById(Long userId, Long taskId);

    /**
     * 获取任务列表（主任务，支持筛选）
     * @param status 状态筛选（可选）
     * @param priority 优先级筛选（可选）
     * @param quadrant 四象限筛选（可选）
     */
    List<TaskVO> list(Long userId, String status, Integer priority, Integer quadrant);

    /**
     * 获取今日任务
     * 截止日期在今天之前（含今天）且未完成的任务
     */
    List<TaskVO> getTodayTasks(Long userId);

    /**
     * 更新任务状态
     * 状态变为DONE时自动设置completedAt
     */
    TaskVO updateStatus(Long userId, Long taskId, String status);

    /**
     * 增加实际番茄数（番茄钟完成时调用）
     */
    void incrementPomodoro(Long userId, Long taskId);
}
