package com.pleps.plepsbackend.service;

import com.pleps.plepsbackend.dto.request.CourseDTO;
import com.pleps.plepsbackend.dto.response.CourseImportResultVO;
import com.pleps.plepsbackend.dto.response.CourseVO;
import com.pleps.plepsbackend.dto.response.ScheduleVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService {

    /**
     * 创建课程
     * @param userId 用户ID
     * @param dto 课程信息
     * @return 创建的课程
     */
    CourseVO create(Long userId, CourseDTO dto);

    /**
     * 更新课程
     * @param userId 用户ID
     * @param courseId 课程ID
     * @param dto 课程信息
     * @return 更新后的课程
     */
    CourseVO update(Long userId, Long courseId, CourseDTO dto);

    /**
     * 删除课程
     * @param userId 用户ID
     * @param courseId 课程ID
     */
    void delete(Long userId, Long courseId);

    /**
     * 获取课程详情
     * @param userId 用户ID
     * @param courseId 课程ID
     * @return 课程详情
     */
    CourseVO getById(Long userId, Long courseId);

    /**
     * 获取用户所有课程
     * @param userId 用户ID
     * @return 课程列表
     */
    List<CourseVO> listByUser(Long userId);

    /**
     * 获取用户指定学期的课程
     * @param userId 用户ID
     * @param term 学期
     * @return 课程列表
     */
    List<CourseVO> listByUserAndTerm(Long userId, String term);

    /**
     * 获取用户某周的课程日程
     * @param userId 用户ID
     * @param term 学期
     * @param week 周次
     * @return 日程列表
     */
    List<ScheduleVO> getWeekSchedule(Long userId, String term, Integer week);

    /**
     * 获取用户某天的课程日程
     * @param userId 用户ID
     * @param term 学期
     * @param week 周次
     * @param dayOfWeek 星期几(1-7)
     * @return 日程列表
     */
    List<ScheduleVO> getDaySchedule(Long userId, String term, Integer week, Integer dayOfWeek);

    /**
     * 导入Excel课表
     * @param userId 用户ID
     * @param file Excel文件
     * @param term 学期（可选，如不提供则从文件中解析）
     * @return 导入结果
     */
    CourseImportResultVO importFromExcel(Long userId, MultipartFile file, String term);
}
