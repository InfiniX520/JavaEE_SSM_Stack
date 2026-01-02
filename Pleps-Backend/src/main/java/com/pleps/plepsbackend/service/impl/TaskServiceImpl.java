package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.TaskDTO;
import com.pleps.plepsbackend.dto.response.TaskVO;
import com.pleps.plepsbackend.entity.Task;
import com.pleps.plepsbackend.entity.Task.TaskStatus;
import com.pleps.plepsbackend.entity.Task.TaskSource;
import com.pleps.plepsbackend.repository.TaskRepository;
import com.pleps.plepsbackend.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务服务实现类
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public TaskVO create(Long userId, TaskDTO dto) {
        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 0);
        task.setQuadrant(dto.getQuadrant());
        task.setEstPomodoros(dto.getEstPomodoros() != null ? dto.getEstPomodoros() : 1);
        task.setDueDate(dto.getDueDate());
        task.setSource(TaskSource.MANUAL);

        // 处理父任务
        if (dto.getParentId() != null) {
            // 验证父任务存在且属于当前用户
            if (!taskRepository.existsByIdAndUserId(dto.getParentId(), userId)) {
                throw new BusinessException(400, "父任务不存在");
            }
            task.setParentId(dto.getParentId());
        }

        task = taskRepository.save(task);
        return toTaskVO(task, true);
    }


    @Override
    @Transactional
    public TaskVO update(Long userId, Long taskId, TaskDTO dto) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        if (dto.getPriority() != null) {
            task.setPriority(dto.getPriority());
        }
        task.setQuadrant(dto.getQuadrant());
        if (dto.getEstPomodoros() != null) {
            task.setEstPomodoros(dto.getEstPomodoros());
        }
        task.setDueDate(dto.getDueDate());

        task = taskRepository.save(task);
        return toTaskVO(task, true);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long taskId) {
        if (!taskRepository.existsByIdAndUserId(taskId, userId)) {
            throw new BusinessException(BusinessException.ErrorCode.NOT_FOUND);
        }
        // 级联删除由JPA处理（CascadeType.ALL）
        taskRepository.deleteById(taskId);
    }

    @Override
    public TaskVO getById(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));
        return toTaskVO(task, true);
    }

    @Override
    public List<TaskVO> list(Long userId, String status, Integer priority, Integer quadrant) {
        List<Task> tasks;

        // 根据筛选条件查询
        if (status != null && !status.isEmpty()) {
            TaskStatus taskStatus = TaskStatus.valueOf(status);
            tasks = taskRepository.findByUserIdAndParentIdIsNullAndStatusOrderByCreatedAtDesc(
                    userId, taskStatus);
        } else if (priority != null) {
            tasks = taskRepository.findByUserIdAndParentIdIsNullAndPriorityOrderByCreatedAtDesc(
                    userId, priority);
        } else if (quadrant != null) {
            tasks = taskRepository.findByUserIdAndParentIdIsNullAndQuadrantOrderByCreatedAtDesc(
                    userId, quadrant);
        } else {
            tasks = taskRepository.findByUserIdAndParentIdIsNullOrderByCreatedAtDesc(userId);
        }

        return tasks.stream()
                .map(task -> toTaskVO(task, true))
                .toList();
    }


    @Override
    public List<TaskVO> getTodayTasks(Long userId) {
        // 今天结束时间
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        
        List<Task> tasks = taskRepository.findTodayTasks(userId, endOfDay);
        return tasks.stream()
                .map(task -> toTaskVO(task, true))
                .toList();
    }

    @Override
    @Transactional
    public TaskVO updateStatus(Long userId, Long taskId, String status) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        TaskStatus newStatus = TaskStatus.valueOf(status);
        task.setStatus(newStatus);

        // 状态变为DONE时自动设置完成时间
        if (newStatus == TaskStatus.DONE) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            // 状态变为非DONE时清除完成时间
            task.setCompletedAt(null);
        }

        task = taskRepository.save(task);
        return toTaskVO(task, true);
    }

    @Override
    @Transactional
    public void incrementPomodoro(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        task.setActPomodoros(task.getActPomodoros() + 1);
        taskRepository.save(task);
    }

    /**
     * Task转TaskVO
     * @param includeChildren 是否包含子任务
     */
    private TaskVO toTaskVO(Task task, boolean includeChildren) {
        List<TaskVO> childrenVOs = new ArrayList<>();
        
        if (includeChildren && task.getParentId() == null) {
            // 只有主任务才查询子任务
            List<Task> children = taskRepository.findByParentIdOrderByCreatedAtAsc(task.getId());
            childrenVOs = children.stream()
                    .map(child -> toTaskVO(child, false))
                    .toList();
        }

        return new TaskVO(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus().name(),
            task.getPriority(),
            task.getQuadrant(),
            task.getEstPomodoros(),
            task.getActPomodoros(),
            task.getDueDate(),
            task.getCompletedAt(),
            task.getSource().name(),
            task.getParentId(),
            childrenVOs,
            task.getCreatedAt(),
            task.getUpdatedAt()
        );
    }
}
