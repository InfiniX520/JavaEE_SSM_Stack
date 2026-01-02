package com.pleps.plepsbackend.repository;

import com.pleps.plepsbackend.entity.PomodoroRecord;
import com.pleps.plepsbackend.entity.PomodoroRecord.PomodoroStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 番茄钟记录数据访问接口
 */
@Repository
public interface PomodoroRecordRepository extends JpaRepository<PomodoroRecord, Long> {

    // 根据用户ID查询所有记录
    List<PomodoroRecord> findByUserIdOrderByStartTimeDesc(Long userId);

    // 根据用户ID和状态查询
    List<PomodoroRecord> findByUserIdAndStatus(Long userId, PomodoroStatus status);

    // 查询用户运行中的番茄钟
    Optional<PomodoroRecord> findFirstByUserIdAndStatus(Long userId, PomodoroStatus status);

    // 根据ID和用户ID查询
    Optional<PomodoroRecord> findByIdAndUserId(Long id, Long userId);

    // 按日期范围查询
    List<PomodoroRecord> findByUserIdAndStartTimeBetweenOrderByStartTimeDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    // 今日记录查询
    @Query("SELECT p FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.startTime >= :startOfDay AND p.startTime < :endOfDay " +
           "ORDER BY p.startTime DESC")
    List<PomodoroRecord> findTodayRecords(
            @Param("userId") Long userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);

    // 分页查询历史记录
    Page<PomodoroRecord> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);

    // 统计今日完成的番茄钟数量
    @Query("SELECT COUNT(p) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startOfDay AND p.startTime < :endOfDay")
    Long countTodayCompleted(
            @Param("userId") Long userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);

    // 统计今日专注时长（秒）
    @Query("SELECT COALESCE(SUM(p.actualDuration), 0) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startOfDay AND p.startTime < :endOfDay")
    Long sumTodayFocusDuration(
            @Param("userId") Long userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);

    // ==================== 统计模块查询方法 ====================

    // 热力图数据：按日期分组统计完成的番茄钟
    @Query("SELECT DATE(p.startTime), COUNT(p), COALESCE(SUM(p.actualDuration), 0) " +
           "FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startDate AND p.startTime < :endDate " +
           "GROUP BY DATE(p.startTime) ORDER BY DATE(p.startTime)")
    List<Object[]> findHeatmapData(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计指定日期范围内完成的番茄数
    @Query("SELECT COUNT(p) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startDate AND p.startTime < :endDate")
    Long countCompletedInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计指定日期范围内中断的番茄数
    @Query("SELECT COUNT(p) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'INTERRUPTED' " +
           "AND p.startTime >= :startDate AND p.startTime < :endDate")
    Long countInterruptedInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计指定日期范围内的总专注时长（秒）
    @Query("SELECT COALESCE(SUM(p.actualDuration), 0) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startDate AND p.startTime < :endDate")
    Long sumFocusDurationInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计指定日期范围内的活跃天数（有完成番茄钟的天数）
    @Query("SELECT COUNT(DISTINCT DATE(p.startTime)) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' " +
           "AND p.startTime >= :startDate AND p.startTime < :endDate")
    Long countActiveDaysInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计用户所有完成的番茄数
    @Query("SELECT COUNT(p) FROM PomodoroRecord p WHERE p.userId = :userId AND p.status = 'COMPLETED'")
    Long countAllCompleted(@Param("userId") Long userId);

    // 统计用户所有番茄数（包括中断）
    @Query("SELECT COUNT(p) FROM PomodoroRecord p WHERE p.userId = :userId")
    Long countAll(@Param("userId") Long userId);

    // 统计用户所有专注时长（秒）
    @Query("SELECT COALESCE(SUM(p.actualDuration), 0) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED'")
    Long sumAllFocusDuration(@Param("userId") Long userId);

    // 获取用户所有有番茄钟记录的日期（用于计算连续天数）
    @Query("SELECT DISTINCT DATE(p.startTime) FROM PomodoroRecord p WHERE p.userId = :userId " +
           "AND p.status = 'COMPLETED' ORDER BY DATE(p.startTime) DESC")
    List<java.sql.Date> findAllActiveDates(@Param("userId") Long userId);
}
