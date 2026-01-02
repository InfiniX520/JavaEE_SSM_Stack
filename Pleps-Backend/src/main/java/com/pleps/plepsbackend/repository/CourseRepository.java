package com.pleps.plepsbackend.repository;

import com.pleps.plepsbackend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 课程数据访问接口
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * 根据用户ID查询所有课程
     */
    List<Course> findByUserId(Long userId);

    /**
     * 根据用户ID和学期查询课程
     */
    List<Course> findByUserIdAndTerm(Long userId, String term);

    /**
     * 根据ID和用户ID查询课程（确保用户只能访问自己的课程）
     */
    Optional<Course> findByIdAndUserId(Long id, Long userId);

    /**
     * 检查课程是否属于指定用户
     */
    boolean existsByIdAndUserId(Long id, Long userId);
}
