package com.pleps.plepsbackend.repository;

import com.pleps.plepsbackend.entity.KptReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * KPT复盘数据访问接口
 */
@Repository
public interface KptReviewRepository extends JpaRepository<KptReview, Long> {

    // 根据用户ID查询所有复盘
    List<KptReview> findByUserId(Long userId);

    // 根据用户ID和日期查询
    Optional<KptReview> findByUserIdAndReviewDate(Long userId, LocalDate reviewDate);

    // 根据ID和用户ID查询
    Optional<KptReview> findByIdAndUserId(Long id, Long userId);

    // 分页查询（按日期倒序）
    Page<KptReview> findByUserIdOrderByReviewDateDesc(Long userId, Pageable pageable);

    // 日期范围查询（用于日历数据）
    List<KptReview> findByUserIdAndReviewDateBetweenOrderByReviewDateAsc(
            Long userId, LocalDate startDate, LocalDate endDate);

    // 检查某日是否已有复盘
    boolean existsByUserIdAndReviewDate(Long userId, LocalDate reviewDate);

    // 查询指定月份有复盘的日期列表（用于日历视图）
    @Query("SELECT r.reviewDate, r.mood FROM KptReview r " +
           "WHERE r.userId = :userId " +
           "AND r.reviewDate >= :startDate AND r.reviewDate <= :endDate " +
           "ORDER BY r.reviewDate ASC")
    List<Object[]> findCalendarData(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 统计用户复盘总数
    long countByUserId(Long userId);

    // 统计指定月份复盘数
    @Query("SELECT COUNT(r) FROM KptReview r " +
           "WHERE r.userId = :userId " +
           "AND r.reviewDate >= :startDate AND r.reviewDate <= :endDate")
    long countByUserIdAndMonth(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
