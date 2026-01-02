package com.pleps.plepsbackend.repository;

import com.pleps.plepsbackend.entity.Task;
import com.pleps.plepsbackend.entity.Task.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 任务数据访问接口
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // 根据ID和用户ID查询（确保用户只能访问自己的任务）
    Optional<Task> findByIdAndUserId(Long id, Long userId);

    // 检查任务是否属于用户
    boolean existsByIdAndUserId(Long id, Long userId);

    // 查询用户所有任务
    List<Task> findByUserId(Long userId);

    // 查询用户的主任务（不含子任务）
    List<Task> findByUserIdAndParentIdIsNullOrderByCreatedAtDesc(Long userId);

    // 按状态查询主任务
    List<Task> findByUserIdAndParentIdIsNullAndStatusOrderByCreatedAtDesc(
            Long userId, TaskStatus status);

    // 查询某任务的子任务
    List<Task> findByParentIdOrderByCreatedAtAsc(Long parentId);

    // 今日任务：截止日期在今天之前（含今天）且未完成的任务
    @Query("SELECT t FROM Task t WHERE t.userId = :userId " +
           "AND t.parentId IS NULL " +
           "AND t.status != 'DONE' " +
           "AND t.dueDate IS NOT NULL " +
           "AND t.dueDate <= :endOfDay " +
           "ORDER BY t.dueDate ASC, t.priority DESC")
    List<Task> findTodayTasks(@Param("userId") Long userId, 
                              @Param("endOfDay") LocalDateTime endOfDay);

    // 按优先级查询
    List<Task> findByUserIdAndParentIdIsNullAndPriorityOrderByCreatedAtDesc(
            Long userId, Integer priority);

    // 按四象限查询
    List<Task> findByUserIdAndParentIdIsNullAndQuadrantOrderByCreatedAtDesc(
            Long userId, Integer quadrant);

    // 统计用户未完成任务数
    long countByUserIdAndStatusNot(Long userId, TaskStatus status);

    // 统计用户今日完成任务数
    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId " +
           "AND t.status = 'DONE' " +
           "AND t.completedAt >= :startOfDay " +
           "AND t.completedAt < :endOfDay")
    long countTodayCompletedTasks(@Param("userId") Long userId,
                                  @Param("startOfDay") LocalDateTime startOfDay,
                                  @Param("endOfDay") LocalDateTime endOfDay);

    // ==================== 统计模块查询方法 ====================

    // 统计用户所有主任务数（不含子任务）
    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.parentId IS NULL")
    Long countAllMainTasks(@Param("userId") Long userId);

    // 统计用户已完成的主任务数
    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.parentId IS NULL AND t.status = 'DONE'")
    Long countCompletedMainTasks(@Param("userId") Long userId);

    // 统计指定日期范围内完成的任务数
    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId " +
           "AND t.parentId IS NULL " +
           "AND t.status = 'DONE' " +
           "AND t.completedAt >= :startDate AND t.completedAt < :endDate")
    Long countCompletedInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 统计指定日期范围内创建的任务数
    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId " +
           "AND t.parentId IS NULL " +
           "AND t.createdAt >= :startDate AND t.createdAt < :endDate")
    Long countCreatedInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
