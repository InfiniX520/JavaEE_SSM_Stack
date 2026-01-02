package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.ReviewDTO;
import com.pleps.plepsbackend.dto.request.TryToTaskDTO;
import com.pleps.plepsbackend.dto.response.ReviewCalendarVO;
import com.pleps.plepsbackend.dto.response.ReviewVO;
import com.pleps.plepsbackend.dto.response.TaskVO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

/**
 * 复盘服务接口
 */
public interface ReviewService {

    /**
     * 创建复盘
     * 每个用户每天只能创建一条复盘
     */
    ReviewVO create(Long userId, ReviewDTO dto);

    /**
     * 更新复盘
     */
    ReviewVO update(Long userId, Long reviewId, ReviewDTO dto);

    /**
     * 按日期获取复盘
     */
    ReviewVO getByDate(Long userId, LocalDate date);

    /**
     * 获取复盘详情
     */
    ReviewVO getById(Long userId, Long reviewId);

    /**
     * 分页获取复盘列表
     */
    Page<ReviewVO> list(Long userId, int page, int size);

    /**
     * 获取月份日历数据
     * 返回指定月份中有复盘记录的日期列表
     */
    List<ReviewCalendarVO> getCalendar(Long userId, int year, int month);

    /**
     * 将Try项转为任务
     * 创建新任务，source设为KPT
     */
    TaskVO convertToTask(Long userId, Long reviewId, TryToTaskDTO dto);

    /**
     * 删除复盘
     */
    void delete(Long userId, Long reviewId);
}
