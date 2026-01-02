package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.ReviewDTO;
import com.pleps.plepsbackend.dto.request.TryToTaskDTO;
import com.pleps.plepsbackend.dto.response.ReviewCalendarVO;
import com.pleps.plepsbackend.dto.response.ReviewVO;
import com.pleps.plepsbackend.dto.response.TaskVO;
import com.pleps.plepsbackend.entity.KptReview;
import com.pleps.plepsbackend.entity.Task;
import com.pleps.plepsbackend.repository.KptReviewRepository;
import com.pleps.plepsbackend.repository.TaskRepository;
import com.pleps.plepsbackend.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * 复盘服务实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private final KptReviewRepository reviewRepository;
    private final TaskRepository taskRepository;

    public ReviewServiceImpl(KptReviewRepository reviewRepository, TaskRepository taskRepository) {
        this.reviewRepository = reviewRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public ReviewVO create(Long userId, ReviewDTO dto) {
        // 检查当日是否已有复盘
        if (reviewRepository.existsByUserIdAndReviewDate(userId, dto.getReviewDate())) {
            throw new BusinessException(400, "该日期已有复盘记录，请直接编辑");
        }

        // 创建复盘
        KptReview review = new KptReview();
        review.setUserId(userId);
        review.setReviewDate(dto.getReviewDate());
        review.setKeepContent(dto.getKeepContent());
        review.setProblemContent(dto.getProblemContent());
        review.setTryContent(dto.getTryContent());
        review.setMood(dto.getMood());
        review.setSummary(dto.getSummary());

        review = reviewRepository.save(review);
        return toVO(review);
    }

    @Override
    @Transactional
    public ReviewVO update(Long userId, Long reviewId, ReviewDTO dto) {
        // 查找复盘并验证归属
        KptReview review = reviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        // 如果修改了日期，检查新日期是否已有复盘
        if (!review.getReviewDate().equals(dto.getReviewDate())) {
            if (reviewRepository.existsByUserIdAndReviewDate(userId, dto.getReviewDate())) {
                throw new BusinessException(400, "该日期已有复盘记录");
            }
            review.setReviewDate(dto.getReviewDate());
        }

        // 更新内容
        review.setKeepContent(dto.getKeepContent());
        review.setProblemContent(dto.getProblemContent());
        review.setTryContent(dto.getTryContent());
        review.setMood(dto.getMood());
        review.setSummary(dto.getSummary());

        review = reviewRepository.save(review);
        return toVO(review);
    }

    @Override
    public ReviewVO getByDate(Long userId, LocalDate date) {
        return reviewRepository.findByUserIdAndReviewDate(userId, date)
                .map(this::toVO)
                .orElse(null);
    }

    @Override
    public ReviewVO getById(Long userId, Long reviewId) {
        return reviewRepository.findByIdAndUserId(reviewId, userId)
                .map(this::toVO)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));
    }

    @Override
    public Page<ReviewVO> list(Long userId, int page, int size) {
        Page<KptReview> reviews = reviewRepository
                .findByUserIdOrderByReviewDateDesc(userId, PageRequest.of(page, size));
        return reviews.map(this::toVO);
    }

    @Override
    public List<ReviewCalendarVO> getCalendar(Long userId, int year, int month) {
        // 计算月份的起止日期
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // 查询日历数据
        List<Object[]> data = reviewRepository.findCalendarData(userId, startDate, endDate);

        return data.stream()
                .map(row -> {
                    LocalDate date = (LocalDate) row[0];
                    Integer mood = (Integer) row[1];
                    return new ReviewCalendarVO(date, mood != null, mood);
                })
                .toList();
    }

    @Override
    @Transactional
    public TaskVO convertToTask(Long userId, Long reviewId, TryToTaskDTO dto) {
        // 验证复盘存在
        reviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        // 创建任务，source设为KPT
        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 0);
        task.setQuadrant(dto.getQuadrant());
        task.setEstPomodoros(dto.getEstPomodoros() != null ? dto.getEstPomodoros() : 1);
        task.setDueDate(dto.getDueDate());
        task.setSource(Task.TaskSource.KPT);
        task.setStatus(Task.TaskStatus.TODO);

        task = taskRepository.save(task);
        return toTaskVO(task);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long reviewId) {
        KptReview review = reviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));
        reviewRepository.delete(review);
    }

    /**
     * 转换为ReviewVO
     */
    private ReviewVO toVO(KptReview review) {
        return new ReviewVO(
                review.getId(),
                review.getUserId(),
                review.getReviewDate(),
                review.getKeepContent(),
                review.getProblemContent(),
                review.getTryContent(),
                review.getMood(),
                review.getSummary(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    /**
     * 转换为TaskVO（简化版，用于返回新创建的任务）
     */
    private TaskVO toTaskVO(Task task) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setTitle(task.getTitle());
        vo.setDescription(task.getDescription());
        vo.setStatus(task.getStatus().name());
        vo.setPriority(task.getPriority());
        vo.setQuadrant(task.getQuadrant());
        vo.setEstPomodoros(task.getEstPomodoros());
        vo.setActPomodoros(task.getActPomodoros());
        vo.setDueDate(task.getDueDate());
        vo.setSource(task.getSource().name());
        vo.setCreatedAt(task.getCreatedAt());
        vo.setUpdatedAt(task.getUpdatedAt());
        return vo;
    }
}
