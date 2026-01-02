-- ============================================
-- 学思录 (PLEPS) - 个人学习规划系统
-- 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 适用于: 大学课程设计项目
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS pleps 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE pleps;

-- ============================================
-- 1. 用户模块
-- ============================================

-- 1.1 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    email VARCHAR(100) NOT NULL COMMENT '邮箱',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email)
) ENGINE=InnoDB COMMENT='用户表';

-- 1.2 用户设置表
CREATE TABLE IF NOT EXISTS user_settings (
    user_id BIGINT PRIMARY KEY COMMENT '用户ID',
    dark_mode TINYINT(1) DEFAULT 0 COMMENT '暗黑模式: 0关闭 1开启',
    pomodoro_duration INT DEFAULT 25 COMMENT '番茄钟时长(分钟)',
    short_break INT DEFAULT 5 COMMENT '短休息时长(分钟)',
    long_break INT DEFAULT 15 COMMENT '长休息时长(分钟)',
    white_noise VARCHAR(20) DEFAULT 'none' COMMENT '白噪音类型',
    semester_start DATE DEFAULT NULL COMMENT '学期开始日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_settings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='用户设置表';

-- ============================================
-- 2. 课程管理模块
-- ============================================

-- 2.1 课程表
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    teacher VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    location VARCHAR(50) DEFAULT NULL COMMENT '默认上课地点',
    color VARCHAR(7) DEFAULT '#4a6fa5' COMMENT '显示颜色',
    term VARCHAR(20) NOT NULL COMMENT '学期(如2024-Fall)',
    credit DECIMAL(3,1) DEFAULT NULL COMMENT '学分',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_user (user_id),
    INDEX idx_course_term (term),
    CONSTRAINT fk_course_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='课程表';

-- 2.2 课程时间安排表
CREATE TABLE IF NOT EXISTS course_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '安排ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    day_of_week TINYINT NOT NULL COMMENT '星期(1-7, 1=周一)',
    start_section TINYINT NOT NULL COMMENT '开始节次',
    end_section TINYINT NOT NULL COMMENT '结束节次',
    location VARCHAR(50) DEFAULT NULL COMMENT '上课地点',
    weeks JSON NOT NULL COMMENT '上课周次[1,2,3...]',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_schedule_course (course_id),
    INDEX idx_schedule_day (day_of_week),
    CONSTRAINT fk_schedule_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='课程时间安排表';

-- ============================================
-- 3. 任务管理模块
-- ============================================

-- 3.1 任务表
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT DEFAULT NULL COMMENT '父任务ID(支持子任务)',
    title VARCHAR(200) NOT NULL COMMENT '任务标题',
    description TEXT DEFAULT NULL COMMENT '任务描述',
    status ENUM('TODO', 'DOING', 'DONE') DEFAULT 'TODO' COMMENT '状态',
    priority TINYINT DEFAULT 0 COMMENT '优先级(0-3, 3最高)',
    quadrant TINYINT DEFAULT NULL COMMENT '四象限(1紧急重要 2重要不紧急 3紧急不重要 4不紧急不重要)',
    est_pomodoros TINYINT DEFAULT 1 COMMENT '预估番茄数',
    act_pomodoros TINYINT DEFAULT 0 COMMENT '实际番茄数',
    due_date DATETIME DEFAULT NULL COMMENT '截止时间',
    completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
    source ENUM('MANUAL', 'KPT') DEFAULT 'MANUAL' COMMENT '来源',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_task_user (user_id),
    INDEX idx_task_status (status),
    INDEX idx_task_due (due_date),
    INDEX idx_task_parent (parent_id),
    CONSTRAINT fk_task_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_parent FOREIGN KEY (parent_id) REFERENCES tasks(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='任务表';

-- ============================================
-- 4. 番茄钟模块
-- ============================================

-- 4.1 番茄钟记录表
CREATE TABLE IF NOT EXISTS pomodoro_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    task_id BIGINT DEFAULT NULL COMMENT '关联任务ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    duration INT NOT NULL DEFAULT 1500 COMMENT '计划时长(秒)',
    actual_duration INT DEFAULT 0 COMMENT '实际时长(秒)',
    status ENUM('RUNNING', 'COMPLETED', 'INTERRUPTED') DEFAULT 'RUNNING' COMMENT '状态',
    interrupt_reason VARCHAR(50) DEFAULT NULL COMMENT '中断原因',
    note VARCHAR(200) DEFAULT NULL COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_pomo_user (user_id),
    INDEX idx_pomo_task (task_id),
    INDEX idx_pomo_date (user_id, start_time),
    CONSTRAINT fk_pomo_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_pomo_task FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE SET NULL
) ENGINE=InnoDB COMMENT='番茄钟记录表';

-- ============================================
-- 5. KPT复盘模块
-- ============================================

-- 5.1 KPT复盘表
CREATE TABLE IF NOT EXISTS kpt_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '复盘ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    review_date DATE NOT NULL COMMENT '复盘日期',
    keep_content TEXT DEFAULT NULL COMMENT 'Keep-保持做得好的',
    problem_content TEXT DEFAULT NULL COMMENT 'Problem-遇到的问题',
    try_content TEXT DEFAULT NULL COMMENT 'Try-尝试改进的',
    mood TINYINT DEFAULT NULL COMMENT '心情(1-5)',
    summary VARCHAR(500) DEFAULT NULL COMMENT '今日总结',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_review_user (user_id),
    INDEX idx_review_date (review_date),
    UNIQUE KEY uk_user_date (user_id, review_date),
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='KPT复盘表';

-- ============================================
-- 6. 统计模块
-- ============================================

-- 6.1 每日统计表(缓存表，定时更新)
CREATE TABLE IF NOT EXISTS daily_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    focus_minutes INT DEFAULT 0 COMMENT '专注时长(分钟)',
    completed_pomodoros INT DEFAULT 0 COMMENT '完成番茄数',
    interrupted_pomodoros INT DEFAULT 0 COMMENT '中断番茄数',
    completed_tasks INT DEFAULT 0 COMMENT '完成任务数',
    created_tasks INT DEFAULT 0 COMMENT '创建任务数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_stats_user (user_id),
    UNIQUE KEY uk_user_date (user_id, stat_date),
    CONSTRAINT fk_stats_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='每日统计表';

-- ============================================
-- 视图定义
-- ============================================

-- 热力图数据视图
CREATE OR REPLACE VIEW v_heatmap AS
SELECT 
    user_id,
    DATE(start_time) AS focus_date,
    COUNT(*) AS pomodoro_count,
    SUM(actual_duration) / 60 AS focus_minutes
FROM pomodoro_records
WHERE status = 'COMPLETED'
GROUP BY user_id, DATE(start_time);

-- 任务统计视图
CREATE OR REPLACE VIEW v_task_stats AS
SELECT 
    user_id,
    COUNT(*) AS total_tasks,
    SUM(status = 'DONE') AS done_tasks,
    SUM(status = 'DOING') AS doing_tasks,
    SUM(status = 'TODO') AS todo_tasks,
    SUM(est_pomodoros) AS total_est,
    SUM(act_pomodoros) AS total_act
FROM tasks
WHERE parent_id IS NULL
GROUP BY user_id;

-- 本周统计视图
CREATE OR REPLACE VIEW v_weekly_stats AS
SELECT 
    user_id,
    YEARWEEK(start_time, 1) AS year_week,
    COUNT(*) AS pomodoro_count,
    SUM(actual_duration) / 60 AS focus_minutes,
    SUM(status = 'COMPLETED') AS completed_count,
    SUM(status = 'INTERRUPTED') AS interrupted_count
FROM pomodoro_records
GROUP BY user_id, YEARWEEK(start_time, 1);

-- ============================================
-- 初始化测试数据
-- ============================================

-- 测试用户 (密码: 123456)
INSERT INTO users (username, email, password_hash) VALUES
('demo', 'demo@pleps.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH'),
('test', 'test@pleps.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH');

-- 用户设置
INSERT INTO user_settings (user_id, pomodoro_duration, short_break, long_break, white_noise) VALUES
(1, 25, 5, 15, 'rain'),
(2, 25, 5, 15, 'none');

-- 示例课程
INSERT INTO courses (user_id, name, teacher, color, term, credit) VALUES
(1, '高等数学', '张教授', '#c45c4a', '2024-Fall', 4.0),
(1, '大学英语', '李老师', '#5d9c7c', '2024-Fall', 3.0),
(1, '数据结构', '王教授', '#4a6fa5', '2024-Fall', 3.5);

-- 示例课程安排
INSERT INTO course_schedules (course_id, day_of_week, start_section, end_section, location, weeks) VALUES
(1, 1, 1, 2, '教学楼A101', '[1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16]'),
(1, 3, 3, 4, '教学楼A101', '[1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16]'),
(2, 2, 1, 2, '外语楼B201', '[1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16]'),
(3, 4, 5, 6, '计算机楼C301', '[1,3,5,7,9,11,13,15]');

-- 示例任务
INSERT INTO tasks (user_id, title, description, status, priority, quadrant, est_pomodoros, due_date) VALUES
(1, '复习高数第三章', '重点复习定积分的计算方法', 'TODO', 2, 1, 4, DATE_ADD(NOW(), INTERVAL 3 DAY)),
(1, '完成英语作业', 'Unit 5 课后练习', 'DOING', 1, 2, 2, DATE_ADD(NOW(), INTERVAL 1 DAY)),
(1, '预习数据结构', '二叉树章节', 'TODO', 1, 2, 3, DATE_ADD(NOW(), INTERVAL 5 DAY));

-- ============================================
-- 完成
-- ============================================
SELECT '学思录(PLEPS)数据库初始化完成!' AS message;
