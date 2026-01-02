package com.pleps.plepsbackend.service.impl;

import com.pleps.plepsbackend.common.BusinessException;
import com.pleps.plepsbackend.dto.request.CourseDTO;
import com.pleps.plepsbackend.dto.request.CourseScheduleDTO;
import com.pleps.plepsbackend.dto.response.CourseImportResultVO;
import com.pleps.plepsbackend.dto.response.CourseScheduleVO;
import com.pleps.plepsbackend.dto.response.CourseVO;
import com.pleps.plepsbackend.dto.response.ScheduleVO;
import com.pleps.plepsbackend.entity.Course;
import com.pleps.plepsbackend.entity.CourseSchedule;
import com.pleps.plepsbackend.repository.CourseRepository;
import com.pleps.plepsbackend.repository.CourseScheduleRepository;
import com.pleps.plepsbackend.service.CourseService;
import com.pleps.plepsbackend.util.ScheduleExcelParser;
import com.pleps.plepsbackend.util.WeekParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseScheduleRepository scheduleRepository;

    public CourseServiceImpl(CourseRepository courseRepository, 
                            CourseScheduleRepository scheduleRepository) {
        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    @Transactional
    public CourseVO create(Long userId, CourseDTO dto) {
        // 创建课程
        Course course = new Course();
        course.setUserId(userId);
        course.setName(dto.getName());
        course.setTeacher(dto.getTeacher());
        course.setLocation(dto.getLocation());
        course.setColor(dto.getColor() != null ? dto.getColor() : "#4a6fa5");
        course.setTerm(dto.getTerm());
        course.setCredit(dto.getCredit());

        course = courseRepository.save(course);

        // 创建时间安排
        if (dto.getSchedules() != null && !dto.getSchedules().isEmpty()) {
            for (CourseScheduleDTO scheduleDTO : dto.getSchedules()) {
                CourseSchedule schedule = createScheduleEntity(course, scheduleDTO);
                course.getSchedules().add(schedule);
            }
            scheduleRepository.saveAll(course.getSchedules());
        }

        return toCourseVO(course);
    }

    @Override
    @Transactional
    public CourseVO update(Long userId, Long courseId, CourseDTO dto) {
        Course course = courseRepository.findByIdAndUserId(courseId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));

        // 更新课程基本信息
        course.setName(dto.getName());
        course.setTeacher(dto.getTeacher());
        course.setLocation(dto.getLocation());
        if (dto.getColor() != null) {
            course.setColor(dto.getColor());
        }
        course.setTerm(dto.getTerm());
        course.setCredit(dto.getCredit());

        // 更新时间安排（先删除旧的，再添加新的）
        if (dto.getSchedules() != null) {
            course.getSchedules().clear();
            for (CourseScheduleDTO scheduleDTO : dto.getSchedules()) {
                CourseSchedule schedule = createScheduleEntity(course, scheduleDTO);
                course.getSchedules().add(schedule);
            }
        }

        course = courseRepository.save(course);
        return toCourseVO(course);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long courseId) {
        if (!courseRepository.existsByIdAndUserId(courseId, userId)) {
            throw new BusinessException(BusinessException.ErrorCode.NOT_FOUND);
        }
        courseRepository.deleteById(courseId);
    }

    @Override
    public CourseVO getById(Long userId, Long courseId) {
        Course course = courseRepository.findByIdAndUserId(courseId, userId)
                .orElseThrow(() -> new BusinessException(BusinessException.ErrorCode.NOT_FOUND));
        return toCourseVO(course);
    }

    @Override
    public List<CourseVO> listByUser(Long userId) {
        List<Course> courses = courseRepository.findByUserId(userId);
        return courses.stream().map(this::toCourseVO).toList();
    }

    @Override
    public List<CourseVO> listByUserAndTerm(Long userId, String term) {
        List<Course> courses = courseRepository.findByUserIdAndTerm(userId, term);
        return courses.stream().map(this::toCourseVO).toList();
    }

    @Override
    public List<ScheduleVO> getWeekSchedule(Long userId, String term, Integer week) {
        List<ScheduleVO> result = new ArrayList<>();
        
        // 获取该学期所有课程
        List<Course> courses = courseRepository.findByUserIdAndTerm(userId, term);
        
        for (Course course : courses) {
            for (CourseSchedule schedule : course.getSchedules()) {
                // 检查该周是否有课
                if (WeekParser.containsWeek(schedule.getWeeks(), week)) {
                    result.add(toScheduleVO(course, schedule));
                }
            }
        }
        
        return result;
    }

    @Override
    public List<ScheduleVO> getDaySchedule(Long userId, String term, Integer week, Integer dayOfWeek) {
        List<ScheduleVO> result = new ArrayList<>();
        
        // 获取该学期该天的所有课程安排
        List<CourseSchedule> schedules = scheduleRepository
                .findByUserIdAndTermAndDayOfWeek(userId, term, dayOfWeek);
        
        for (CourseSchedule schedule : schedules) {
            // 检查该周是否有课
            if (WeekParser.containsWeek(schedule.getWeeks(), week)) {
                result.add(toScheduleVO(schedule.getCourse(), schedule));
            }
        }
        
        return result;
    }

    /**
     * 创建CourseSchedule实体
     */
    private CourseSchedule createScheduleEntity(Course course, CourseScheduleDTO dto) {
        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourse(course);
        schedule.setDayOfWeek(dto.getDayOfWeek());
        schedule.setStartSection(dto.getStartSection());
        schedule.setEndSection(dto.getEndSection());
        schedule.setLocation(dto.getLocation());
        
        // 处理周次：优先使用weeks列表，其次解析weeksStr
        List<Integer> weeks;
        if (dto.getWeeks() != null && !dto.getWeeks().isEmpty()) {
            weeks = dto.getWeeks();
        } else if (dto.getWeeksStr() != null && !dto.getWeeksStr().isEmpty()) {
            weeks = WeekParser.parse(dto.getWeeksStr());
        } else {
            weeks = new ArrayList<>();
        }
        schedule.setWeeks(WeekParser.toJson(weeks));
        
        return schedule;
    }

    /**
     * Course转CourseVO
     */
    private CourseVO toCourseVO(Course course) {
        List<CourseScheduleVO> scheduleVOs = course.getSchedules().stream()
                .map(this::toScheduleVO)
                .toList();
        
        return new CourseVO(
            course.getId(),
            course.getName(),
            course.getTeacher(),
            course.getLocation(),
            course.getColor(),
            course.getTerm(),
            course.getCredit(),
            scheduleVOs
        );
    }

    /**
     * CourseSchedule转CourseScheduleVO
     */
    private CourseScheduleVO toScheduleVO(CourseSchedule schedule) {
        return new CourseScheduleVO(
            schedule.getId(),
            schedule.getDayOfWeek(),
            schedule.getStartSection(),
            schedule.getEndSection(),
            schedule.getLocation(),
            WeekParser.fromJson(schedule.getWeeks())
        );
    }

    /**
     * 转换为日程视图VO
     */
    private ScheduleVO toScheduleVO(Course course, CourseSchedule schedule) {
        return new ScheduleVO(
            course.getId(),
            course.getName(),
            course.getTeacher(),
            course.getColor(),
            schedule.getDayOfWeek(),
            schedule.getStartSection(),
            schedule.getEndSection(),
            schedule.getLocation() != null ? schedule.getLocation() : course.getLocation(),
            WeekParser.fromJson(schedule.getWeeks())
        );
    }

    @Override
    @Transactional
    public CourseImportResultVO importFromExcel(Long userId, MultipartFile file, String term) {
        CourseImportResultVO result = new CourseImportResultVO();
        
        try {
            // 解析Excel文件
            ScheduleExcelParser.ParseResult parseResult = ScheduleExcelParser.parse(file);
            
            // 确定学期
            String finalTerm = term;
            if (finalTerm == null || finalTerm.isEmpty()) {
                finalTerm = parseResult.getTerm();
            }
            if (finalTerm == null || finalTerm.isEmpty()) {
                finalTerm = "2024-2025-2"; // 默认学期
            }
            result.setTerm(finalTerm);
            
            // 记录解析错误
            for (String error : parseResult.getErrors()) {
                result.addError(0, error);
            }
            
            // 合并同名同教师的课程
            Map<String, Course> courseMap = new HashMap<>();
            int colorIndex = 0;
            
            for (ScheduleExcelParser.ParsedCourse parsed : parseResult.getCourses()) {
                // 生成课程唯一键：课程名+教师
                String key = parsed.getName() + "_" + (parsed.getTeacher() != null ? parsed.getTeacher() : "");
                
                Course course = courseMap.get(key);
                if (course == null) {
                    // 创建新课程
                    course = new Course();
                    course.setUserId(userId);
                    course.setName(parsed.getName());
                    course.setTeacher(parsed.getTeacher());
                    course.setLocation(parsed.getLocation());
                    course.setColor(ScheduleExcelParser.getPresetColor(colorIndex++));
                    course.setTerm(finalTerm);
                    courseMap.put(key, course);
                }
                
                // 添加时间安排
                CourseSchedule schedule = new CourseSchedule();
                schedule.setCourse(course);
                schedule.setDayOfWeek(parsed.getDayOfWeek());
                schedule.setStartSection(parsed.getStartSection());
                schedule.setEndSection(parsed.getEndSection());
                schedule.setLocation(parsed.getLocation());
                schedule.setWeeks(WeekParser.toJson(parsed.getWeeks()));
                course.getSchedules().add(schedule);
                
                // 更新课程默认地点（取第一个有效地点）
                if (course.getLocation() == null && parsed.getLocation() != null) {
                    course.setLocation(parsed.getLocation());
                }
            }
            
            // 保存所有课程
            result.setTotalRows(parseResult.getCourses().size());
            List<CourseVO> savedCourses = new ArrayList<>();
            
            for (Course course : courseMap.values()) {
                try {
                    Course saved = courseRepository.save(course);
                    scheduleRepository.saveAll(saved.getSchedules());
                    savedCourses.add(toCourseVO(saved));
                    result.setSuccessCount(result.getSuccessCount() + course.getSchedules().size());
                } catch (Exception e) {
                    result.addError(0, "保存课程失败: " + course.getName() + " - " + e.getMessage());
                    result.setFailCount(result.getFailCount() + course.getSchedules().size());
                }
            }
            
            result.setCourses(savedCourses);
            
        } catch (IOException e) {
            result.addError(0, "文件读取失败: " + e.getMessage());
        } catch (Exception e) {
            result.addError(0, "解析失败: " + e.getMessage());
        }
        
        return result;
    }
}
