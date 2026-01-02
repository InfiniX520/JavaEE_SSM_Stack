package com.pleps.plepsbackend.repository;

import com.pleps.plepsbackend.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 课程时间安排数据访问接口
 */
@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {

    /**
     * 根据课程ID查询所有时间安排
     */
    List<CourseSchedule> findByCourseId(Long courseId);

    /**
     * 根据课程ID删除所有时间安排
     */
    void deleteByCourseId(Long courseId);

    /**
     * 查询用户某天的课程安排
     */
    @Query("SELECT cs FROM CourseSchedule cs " +
           "JOIN cs.course c " +
           "WHERE c.userId = :userId AND cs.dayOfWeek = :dayOfWeek")
    List<CourseSchedule> findByUserIdAndDayOfWeek(
            @Param("userId") Long userId, 
            @Param("dayOfWeek") Integer dayOfWeek);

    /**
     * 查询用户某学期某天的课程安排
     */
    @Query("SELECT cs FROM CourseSchedule cs " +
           "JOIN cs.course c " +
           "WHERE c.userId = :userId AND c.term = :term AND cs.dayOfWeek = :dayOfWeek")
    List<CourseSchedule> findByUserIdAndTermAndDayOfWeek(
            @Param("userId") Long userId,
            @Param("term") String term,
            @Param("dayOfWeek") Integer dayOfWeek);
}
