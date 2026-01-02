package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.PomodoroStartDTO;
import com.pleps.plepsbackend.dto.request.PomodoroStopDTO;
import com.pleps.plepsbackend.dto.response.PomodoroRecordVO;
import com.pleps.plepsbackend.entity.PomodoroRecord;
import com.pleps.plepsbackend.entity.PomodoroRecord.PomodoroStatus;
import com.pleps.plepsbackend.entity.Task;
import com.pleps.plepsbackend.repository.PomodoroRecordRepository;
import com.pleps.plepsbackend.repository.TaskRepository;
import com.pleps.plepsbackend.service.PomodoroService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * 番茄钟服务实现类
 */
@Service
public class PomodoroServiceImpl implements PomodoroService {

    private final PomodoroRecordRepository pomodoroRepository;
    private final TaskRepository taskRepository;

    public PomodoroServiceImpl(PomodoroRecordRepository pomodoroRepository, 
                               TaskRepository taskRepository) {
        this.pomodoroRepository = pomodoroRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public PomodoroRecordVO start(Long userId, PomodoroStartDTO dto) {
        // 检查是否有运行中的番茄钟
        Optional<PomodoroRecord> running = pomodoroRepository
                .findFirstByUserIdAndStatus(userId, PomodoroStatus.RUNNING);
        if (running.isPresent()) {
            throw new BusinessException(400, "已有运行中的番茄钟，请先结束");
        }

        // 验证任务存在（如果指定了taskId）
        String taskTitle = null;
        if (dto.getTaskId() != null) {
            Task task = taskRepository.findByIdAndUserId(dto.getTaskId(), userId)
                    .orElseThrow(() -> new BusinessException(400, "任务不存在"));
            taskTitle = task.getTitle();
        }

        // 创建番茄钟记录
        PomodoroRecord record = new PomodoroRecord();
        record.setUserId(userId);
        record.setTaskId(dto.getTaskId());
        record.setStartTime(LocalDateTime.now());
        record.setDuration(dto.getDuration() != null ? dto.getDuration() : 1500);
        record.setStatus(PomodoroStatus.RUNNING);

        record = pomodoroRepository.save(record);
        return toVO(record, taskTitle);
    }

    @Override
    @Transactional
    public PomodoroRecordVO pause(Long userId, Long recordId) {
        PomodoroRecord record = pomodoroRepository.findByIdAndUserId(recordId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        if (record.getStatus() != PomodoroStatus.RUNNING) {
            throw new BusinessException(400, "番茄钟未在运行中");
        }

        // 计算已用时长
        long seconds = ChronoUnit.SECONDS.between(record.getStartTime(), LocalDateTime.now());
        record.setActualDuration((int) seconds);
        record.setEndTime(LocalDateTime.now());
        record.setStatus(PomodoroStatus.INTERRUPTED);
        record.setInterruptReason("暂停");

        record = pomodoroRepository.save(record);
        return toVO(record, getTaskTitle(record.getTaskId(), userId));
    }

    @Override
    @Transactional
    public PomodoroRecordVO resume(Long userId, Long recordId) {
        // 获取原记录信息
        PomodoroRecord oldRecord = pomodoroRepository.findByIdAndUserId(recordId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        // 检查是否有运行中的番茄钟
        Optional<PomodoroRecord> running = pomodoroRepository
                .findFirstByUserIdAndStatus(userId, PomodoroStatus.RUNNING);
        if (running.isPresent()) {
            throw new BusinessException(400, "已有运行中的番茄钟");
        }

        // 创建新的番茄钟记录继续
        PomodoroRecord newRecord = new PomodoroRecord();
        newRecord.setUserId(userId);
        newRecord.setTaskId(oldRecord.getTaskId());
        newRecord.setStartTime(LocalDateTime.now());
        // 剩余时长 = 计划时长 - 已用时长
        int remaining = oldRecord.getDuration() - (oldRecord.getActualDuration() != null ? oldRecord.getActualDuration() : 0);
        newRecord.setDuration(Math.max(remaining, 60)); // 至少1分钟
        newRecord.setStatus(PomodoroStatus.RUNNING);

        newRecord = pomodoroRepository.save(newRecord);
        return toVO(newRecord, getTaskTitle(newRecord.getTaskId(), userId));
    }

    @Override
    @Transactional
    public PomodoroRecordVO stop(Long userId, Long recordId, PomodoroStopDTO dto) {
        PomodoroRecord record = pomodoroRepository.findByIdAndUserId(recordId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        if (record.getStatus() != PomodoroStatus.RUNNING) {
            throw new BusinessException(400, "番茄钟未在运行中");
        }

        // 计算实际时长
        long seconds = ChronoUnit.SECONDS.between(record.getStartTime(), LocalDateTime.now());
        record.setActualDuration((int) seconds);
        record.setEndTime(LocalDateTime.now());

        // 设置状态
        PomodoroStatus status = PomodoroStatus.valueOf(dto.getStatus());
        record.setStatus(status);
        record.setInterruptReason(dto.getInterruptReason());
        record.setNote(dto.getNote());

        record = pomodoroRepository.save(record);

        // 如果完成且关联了任务，增加任务的实际番茄数
        if (status == PomodoroStatus.COMPLETED && record.getTaskId() != null) {
            taskRepository.findByIdAndUserId(record.getTaskId(), userId)
                    .ifPresent(task -> {
                        task.setActPomodoros(task.getActPomodoros() + 1);
                        taskRepository.save(task);
                    });
        }

        return toVO(record, getTaskTitle(record.getTaskId(), userId));
    }

    @Override
    public List<PomodoroRecordVO> getTodayRecords(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        List<PomodoroRecord> records = pomodoroRepository
                .findTodayRecords(userId, startOfDay, endOfDay);

        return records.stream()
                .map(r -> toVO(r, getTaskTitle(r.getTaskId(), userId)))
                .toList();
    }

    @Override
    public Page<PomodoroRecordVO> getHistory(Long userId, int page, int size) {
        Page<PomodoroRecord> records = pomodoroRepository
                .findByUserIdOrderByStartTimeDesc(userId, PageRequest.of(page, size));

        return records.map(r -> toVO(r, getTaskTitle(r.getTaskId(), userId)));
    }

    @Override
    public PomodoroRecordVO getRunning(Long userId) {
        return pomodoroRepository.findFirstByUserIdAndStatus(userId, PomodoroStatus.RUNNING)
                .map(r -> toVO(r, getTaskTitle(r.getTaskId(), userId)))
                .orElse(null);
    }

    /**
     * 获取任务标题
     */
    private String getTaskTitle(Long taskId, Long userId) {
        if (taskId == null) return null;
        return taskRepository.findByIdAndUserId(taskId, userId)
                .map(Task::getTitle)
                .orElse(null);
    }

    /**
     * 转换为VO
     */
    private PomodoroRecordVO toVO(PomodoroRecord record, String taskTitle) {
        return new PomodoroRecordVO(
                record.getId(),
                record.getTaskId(),
                taskTitle,
                record.getStartTime(),
                record.getEndTime(),
                record.getDuration(),
                record.getActualDuration(),
                record.getStatus().name(),
                record.getInterruptReason(),
                record.getNote(),
                record.getCreatedAt()
        );
    }
}
