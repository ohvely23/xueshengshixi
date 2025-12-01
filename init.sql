-- 学生实习管理系统 - 数据库初始化脚本

-- 删除旧数据库（如果存在）
DROP DATABASE IF EXISTS xuesheng_shixi;

-- 创建数据库
CREATE DATABASE xuesheng_shixi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE xuesheng_shixi;

-- ========================================
-- 用户权限表（RBAC）
-- ========================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status INT DEFAULT 0 COMMENT '账号状态：0-正常 1-封禁',
    first_login INT DEFAULT 1 COMMENT '是否首次登录：0-否 1-是',
    avatar VARCHAR(255) COMMENT '头像',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色代码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) COMMENT '角色描述',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role_code (role_code)
) COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限代码',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    resource_type VARCHAR(20) COMMENT '资源类型：menu-菜单 button-按钮',
    resource_path VARCHAR(255) COMMENT '资源路径',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_permission_code (permission_code)
) COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_role_id (role_id),
    INDEX idx_permission_id (permission_id)
) COMMENT='角色权限关联表';

-- ========================================
-- 业务表
-- ========================================

-- 学生信息表
CREATE TABLE IF NOT EXISTS student_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    student_no VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    major VARCHAR(100) COMMENT '专业',
    class_name VARCHAR(50) COMMENT '班级',
    grade VARCHAR(20) COMMENT '年级',
    teacher_id BIGINT COMMENT '导师ID',
    profile TEXT COMMENT '个人简介',
    resume_path VARCHAR(255) COMMENT '简历文件路径',
    internship_status INT DEFAULT 0 COMMENT '实习状态：0-未开始 1-实习中 2-已完成',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_student_no (student_no)
) COMMENT='学生信息表';

-- 导师信息表
CREATE TABLE IF NOT EXISTS teacher_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '导师ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    teacher_no VARCHAR(50) NOT NULL UNIQUE COMMENT '工号',
    title VARCHAR(50) COMMENT '职称',
    department VARCHAR(100) COMMENT '所属院系',
    expertise VARCHAR(255) COMMENT '专业领域',
    profile TEXT COMMENT '个人简介',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_teacher_no (teacher_no)
) COMMENT='导师信息表';

-- 企业信息表
CREATE TABLE IF NOT EXISTS company_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
    user_id BIGINT NOT NULL COMMENT '企业负责人用户ID',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    company_type VARCHAR(50) COMMENT '企业类型',
    industry VARCHAR(100) COMMENT '行业',
    scale VARCHAR(50) COMMENT '规模',
    address VARCHAR(255) COMMENT '地址',
    introduction TEXT COMMENT '企业介绍',
    logo VARCHAR(255) COMMENT '企业logo',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_company_name (company_name)
) COMMENT='企业信息表';

-- 岗位信息表
CREATE TABLE IF NOT EXISTS job_position (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '岗位ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    position_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
    position_type VARCHAR(50) COMMENT '岗位类型',
    work_location VARCHAR(200) COMMENT '工作地点',
    salary_range VARCHAR(50) COMMENT '薪资范围',
    salary_min DECIMAL(10,2) COMMENT '薪资最低值',
    salary_max DECIMAL(10,2) COMMENT '薪资最高值',
    recruit_number INT DEFAULT 1 COMMENT '招聘人数',
    hired_number INT DEFAULT 0 COMMENT '已招人数',
    requirements TEXT COMMENT '岗位要求',
    responsibilities TEXT COMMENT '岗位职责',
    status INT DEFAULT 0 COMMENT '岗位状态：0-招聘中 1-暂停投递 2-已下架',
    publish_time DATETIME COMMENT '发布时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_id (company_id),
    INDEX idx_status (status),
    INDEX idx_publish_time (publish_time)
) COMMENT='岗位信息表';

-- 求职申请表
CREATE TABLE IF NOT EXISTS job_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    position_id BIGINT NOT NULL COMMENT '岗位ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    resume_path VARCHAR(255) COMMENT '简历路径',
    cover_letter TEXT COMMENT '求职信',
    send_to_teacher INT DEFAULT 0 COMMENT '是否同时发送给导师：0-否 1-是',
    status INT DEFAULT 0 COMMENT '申请状态：0-待审核 1-已查看 2-面试通知 3-已录用 4-已拒绝 5-实习结束待确认 6-实习已完成',
    company_feedback TEXT COMMENT '企业反馈',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_position_id (position_id),
    INDEX idx_company_id (company_id),
    INDEX idx_status (status)
) COMMENT='求职申请表';

-- 实习计划表
CREATE TABLE IF NOT EXISTS internship_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '计划ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    teacher_id BIGINT NOT NULL COMMENT '导师ID',
    plan_name VARCHAR(200) NOT NULL COMMENT '计划名称',
    plan_content TEXT COMMENT '计划内容',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    targets TEXT COMMENT '目标要求',
    status INT DEFAULT 0 COMMENT '完成状态：0-未开始 1-进行中 2-超前 3-落后 4-已完成',
    progress INT DEFAULT 0 COMMENT '完成进度（百分比）',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_status (status)
) COMMENT='实习计划表';

-- 周报表
CREATE TABLE IF NOT EXISTS weekly_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '周报ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    title VARCHAR(200) NOT NULL COMMENT '周报标题',
    work_content TEXT COMMENT '本周工作内容',
    gains TEXT COMMENT '本周收获',
    problems TEXT COMMENT '遇到的问题',
    next_week_plan TEXT COMMENT '下周计划',
    week_start_date DATE COMMENT '周报开始日期',
    week_end_date DATE COMMENT '周报结束日期',
    company_comment TEXT COMMENT '企业负责人评价',
    teacher_comment TEXT COMMENT '导师评价',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_company_id (company_id),
    INDEX idx_week_date (week_start_date)
) COMMENT='周报表';

-- 评价表
CREATE TABLE IF NOT EXISTS evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    evaluation_type INT NOT NULL COMMENT '评价类型：1-导师评价学生 2-学生评价导师 3-企业评价学生 4-学生评价企业',
    evaluator_id BIGINT NOT NULL COMMENT '评价人ID',
    evaluated_id BIGINT NOT NULL COMMENT '被评价人ID',
    related_id BIGINT COMMENT '关联ID（企业ID或其他）',
    rating INT COMMENT '评分（1-5）',
    content TEXT COMMENT '评价内容',
    is_anonymous INT DEFAULT 0 COMMENT '是否匿名：0-否 1-是',
    tags VARCHAR(500) COMMENT '评价标签（JSON格式）',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_evaluation_type (evaluation_type),
    INDEX idx_evaluator_id (evaluator_id),
    INDEX idx_evaluated_id (evaluated_id)
) COMMENT='评价表';

-- 新闻表
CREATE TABLE IF NOT EXISTS news (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '新闻ID',
    publisher_id BIGINT NOT NULL COMMENT '发布者ID（导师）',
    title VARCHAR(200) NOT NULL COMMENT '新闻标题',
    content TEXT COMMENT '新闻内容',
    cover_image VARCHAR(255) COMMENT '封面图片',
    news_type INT DEFAULT 1 COMMENT '新闻类型：1-招聘推荐 2-实习指导 3-通知公告',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status INT DEFAULT 1 COMMENT '发布状态：0-草稿 1-已发布',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_publisher_id (publisher_id),
    INDEX idx_news_type (news_type),
    INDEX idx_status (status)
) COMMENT='新闻表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operation_type VARCHAR(50) COMMENT '操作类型',
    description VARCHAR(500) COMMENT '操作描述',
    module VARCHAR(50) COMMENT '操作模块',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    status INT DEFAULT 1 COMMENT '操作结果：0-失败 1-成功',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operator_id (operator_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_create_time (create_time)
) COMMENT='操作日志表';

-- ========================================
-- 初始化数据
-- ========================================

-- 插入角色数据
INSERT INTO sys_role (role_code, role_name, description) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限'),
('STUDENT', '学生', '学生用户，可以查看岗位、投递简历、提交周报等'),
('TEACHER', '导师', '导师用户，可以管理学生、发布新闻、制定实习计划等'),
('COMPANY', '企业负责人', '企业负责人，可以发布岗位、查看简历、评价学生等');

-- 插入管理员用户（密码：123456）
INSERT INTO sys_user (username, password, real_name, email, phone, status, first_login) VALUES
('admin', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '系统管理员', 'admin@xuesheng.com', '13800000000', 0, 0);

-- 分配管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 插入导师用户（密码：123456）
INSERT INTO sys_user (username, password, real_name, email, phone, status, first_login) VALUES
('teacher001', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '张教授', '1539897563@qq.com', '13800000001', 0, 1),
('teacher002', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '李老师', 'li@xuesheng.com', '13800000002', 0, 1);

-- 分配导师角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (2, 3), (3, 3);

-- 插入导师信息
INSERT INTO teacher_info (user_id, teacher_no, title, department, expertise, profile) VALUES
(2, 'T001', '教授', '计算机学院', 'Java开发,大数据', '资深Java开发专家，具有20年教学经验'),
(3, 'T002', '副教授', '软件学院', 'Web开发,前端技术', '前端技术专家，擅长Vue和React框架');

-- 插入学生用户（密码：123456）
INSERT INTO sys_user (username, password, real_name, email, phone, status, first_login) VALUES
('student001', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '王小明', '1643565694@qq.com', '13900000001', 0, 1),
('student002', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '刘小红', 'liu@student.com', '13900000002', 0, 1),
('student003', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '陈小华', 'chen@student.com', '13900000003', 0, 1);

-- 分配学生角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (4, 2), (5, 2), (6, 2);

-- 插入学生信息
INSERT INTO student_info (user_id, student_no, major, class_name, grade, teacher_id, profile, internship_status) VALUES
(4, '2021001', '软件工程', '软件21-1班', '2021级', 1, '熟悉Java、Spring Boot等技术栈', 0),
(5, '2021002', '计算机科学与技术', '计科21-1班', '2021级', 1, '掌握Python、机器学习基础', 0),
(6, '2021003', '信息管理与信息系统', '信管21-1班', '2021级', 2, '熟悉前端开发，Vue、React', 0);

-- 插入企业用户（密码：123456）
INSERT INTO sys_user (username, password, real_name, email, phone, status, first_login) VALUES
('company001', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '张经理', 'zhang@company.com', '13700000001', 0, 1),
('company002', '$2a$10$7cCVpX80iIsC9E8N1PG/O.Y5Oti21CiJxCQ9Dm3hRAbVlQhe2LPf2', '李总监', 'li@company.com', '13700000002', 0, 1);

-- 分配企业角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (7, 4), (8, 4);

-- 插入企业信息
INSERT INTO company_info (user_id, company_name, credit_code, company_type, industry, scale, address, introduction, contact_person, contact_phone) VALUES
(7, '阿里巴巴科技有限公司', '91330000000000001X', '有限责任公司', '互联网', '10000人以上', '浙江省杭州市西湖区', '全球领先的互联网公司，致力于让天下没有难做的生意', '张经理', '13700000001'),
(8, '腾讯科技有限公司', '91440300000000002Y', '有限责任公司', '互联网', '10000人以上', '广东省深圳市南山区', '中国领先的互联网增值服务提供商，致力于通过互联网服务提升人类生活品质', '李总监', '13700000002');

-- 插入岗位信息
INSERT INTO job_position (company_id, position_name, position_type, work_location, salary_range, salary_min, salary_max, recruit_number, hired_number, requirements, responsibilities, status, publish_time) VALUES
(1, 'Java开发工程师（实习）', '技术开发', '杭州', '3000-5000元/月', 3000, 5000, 5, 0, '1. 计算机相关专业本科及以上学历\n2. 熟悉Java编程语言\n3. 了解Spring Boot框架\n4. 有良好的学习能力和团队协作精神', '1. 参与公司项目开发\n2. 编写高质量代码\n3. 参与需求分析和设计\n4. 配合团队完成项目任务', 0, NOW()),
(1, '前端开发工程师（实习）', '技术开发', '杭州', '3000-4500元/月', 3000, 4500, 3, 0, '1. 计算机相关专业在读或应届毕业生\n2. 熟悉HTML、CSS、JavaScript\n3. 熟练使用Vue或React框架\n4. 有作品展示者优先', '1. 负责公司产品前端页面开发\n2. 与后端工程师协作完成功能\n3. 优化前端性能\n4. 解决浏览器兼容性问题', 0, NOW()),
(2, 'Python开发实习生', '技术开发', '深圳', '3500-5000元/月', 3500, 5000, 4, 0, '1. 本科及以上学历，计算机相关专业\n2. 熟悉Python编程\n3. 了解Django或Flask框架\n4. 对数据分析有兴趣者优先', '1. 参与后端服务开发\n2. 数据处理和分析\n3. 接口开发和维护\n4. 编写技术文档', 0, NOW()),
(2, '测试工程师（实习）', '测试质量', '深圳', '2500-4000元/月', 2500, 4000, 3, 0, '1. 本科及以上学历\n2. 了解软件测试流程\n3. 细心负责，有耐心\n4. 有自动化测试经验者优先', '1. 执行测试用例\n2. 提交和跟踪Bug\n3. 编写测试报告\n4. 参与测试流程优化', 0, NOW());

-- 插入导师发布的新闻
INSERT INTO news (publisher_id, title, content, news_type, view_count, status) VALUES
(1, '阿里巴巴2024春季实习生招聘开始了！', '阿里巴巴集团2024春季实习生招聘正式启动，面向2024年、2025年毕业的在校生。岗位覆盖技术、产品、运营等多个方向。实习期间表现优秀者可获得转正机会。欢迎同学们积极投递！', 1, 50, 1),
(1, '如何准备技术面试？', '技术面试是获得实习机会的关键环节。本文将从数据结构、算法、项目经验等方面为大家介绍如何准备技术面试...', 2, 120, 1),
(2, '前端开发实习生面试指南', '前端开发岗位面试通常会考察HTML、CSS、JavaScript基础，以及主流框架的使用。本文总结了常见的前端面试题...', 2, 85, 1);

-- 插入实习计划示例
INSERT INTO internship_plan (student_id, teacher_id, plan_name, plan_content, start_date, end_date, targets, status, progress) VALUES
(1, 1, '王小明2024春季实习计划', '本学期实习计划旨在帮助学生掌握企业级Java开发技能，了解实际项目开发流程。', '2024-03-01', '2024-06-30', '1. 熟练掌握Spring Boot框架\n2. 参与至少1个完整项目\n3. 学习团队协作和项目管理\n4. 提升代码质量和规范性', 0, 0);

-- 插入评价记录示例
INSERT INTO evaluation (evaluator_id, evaluated_id, evaluation_type, related_id, rating, content, is_anonymous, create_time) VALUES
(1, 2, 1, 1, 4, '王小明同学在实习期间表现优秀，工作认真负责，学习能力强，能够快速掌握新技术。希望继续保持。', 0, NOW()),
(1, 3, 1, 1, 5, '李小红同学表现出色，项目完成质量高，团队协作能力强，是一名优秀的实习生。', 0, NOW()),
(2, 1, 2, 1, 5, '张教授指导认真负责，对学生的问题总是耐心解答，是一位非常优秀的导师。', 0, NOW()),
(1, 2, 3, 1, 4, '该学生在实习期间表现良好，技术能力扎实，能独立完成分配的任务。', 0, NOW()),
(2, 1, 4, 1, 4, '阿里巴巴实习氛围很好，导师专业，能学到很多实战经验。', 0, NOW());

-- 插入操作日志示例
INSERT INTO operation_log (operator_id, operation_type, description, ip_address, create_time) VALUES
(1, '用户登录', '管理员登录系统', '127.0.0.1', NOW()),
(1, '用户管理', '管理员创建了新用户：teacher001', '127.0.0.1', NOW()),
(1, '用户管理', '管理员创建了新用户：student001', '127.0.0.1', NOW()),
(2, '用户登录', '导师 张教授 登录系统', '192.168.1.101', NOW()),
(3, '用户登录', '学生 王小明 登录系统', '192.168.1.102', NOW()),
(1, '岗位管理', '企业发布新岗位：Java开发实习生', '192.168.1.103', NOW()),
(1, '学生管理', '管理员为学生 王小明 分配了导师', '127.0.0.1', NOW()),
(3, '求职申请', '学生 王小明 申请了岗位：Java开发实习生', '192.168.1.102', NOW()),
(1, '应聘管理', '企业通过了学生 王小明 的求职申请', '192.168.1.103', NOW()),
(2, '评价管理', '导师 张教授 评价了学生 王小明', '192.168.1.101', NOW()),
(1, '系统设置', '管理员修改了系统配置', '127.0.0.1', NOW()),
(3, '密码修改', '学生 王小明 修改了登录密码', '192.168.1.102', NOW()),
(1, '用户管理', '管理员重置了用户 student002 的密码', '127.0.0.1', NOW()),
(2, '周报管理', '学生提交了第1周实习周报', '192.168.1.102', NOW()),
(1, '周报审核', '导师审阅并评价了学生的周报', '192.168.1.101', NOW());

COMMIT;

-- 输出初始化完成信息
SELECT '========================================' AS '';
SELECT '数据库初始化完成！' AS '';
SELECT '========================================' AS '';
SELECT '默认账号信息：' AS '';
SELECT '管理员: admin / 123456' AS '';
SELECT '导师1: teacher001 / 123456' AS '';
SELECT '导师2: teacher002 / 123456' AS '';
SELECT '学生1: student001 / 123456' AS '';
SELECT '学生2: student002 / 123456' AS '';
SELECT '学生3: student003 / 123456' AS '';
SELECT '企业1: company001 / 123456' AS '';
SELECT '企业2: company002 / 123456' AS '';
SELECT '========================================' AS '';

