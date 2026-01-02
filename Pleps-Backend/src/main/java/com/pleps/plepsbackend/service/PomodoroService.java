package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.PomodoroStartDTO;
import com.pleps.plepsbackend.dto.request.PomodoroStopDTO;
import com.pleps.plepsbackend.dto.response.PomodoroRecordVO;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 番茄钟服务接口
 */
public interface PomodoroService {

    /**
     * 开始番茄钟
     */
    PomodoroRecordVO start(Long userId, PomodoroStartDTO dto);

    /**
     * 暂停番茄钟（记录当前时长，状态改为INTERRUPTED）
     */
    PomodoroRecordVO pause(Long userId, Long recordId);

    /**
     * 继续番茄钟（创建新记录继续）
     */
    PomodoroRecordVO resume(Long userId, Long recordId);

    /**
     * 结束番茄钟（完成或中断）
     */
    PomodoroRecordVO stop(Long userId, Long recordId, PomodoroStopDTO dto);

    /**
     * 获取今日番茄钟记录
     */
    List<PomodoroRecordVO> getTodayRecords(Long userId);

    /**
     * 获取历史记录（分页）
     */
    Page<PomodoroRecordVO> getHistory(Long userId, int page, int size);

    /**
     * 获取当前运行中的番茄钟
     */
    PomodoroRecordVO getRunning(Long userId);
}
