-- 创建数据库
CREATE DATABASE IF NOT EXISTS patent_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE patent_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'REVIEWER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 专利表
CREATE TABLE IF NOT EXISTS patents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patent_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    summary VARCHAR(500),
    description TEXT,
    claims TEXT,
    applicant VARCHAR(100),
    inventor VARCHAR(100),
    patent_type VARCHAR(50),
    status VARCHAR(50),
    application_date DATE,
    publication_date DATE,
    grant_date DATE,
    ipc_number VARCHAR(100),
    priority_number VARCHAR(50),
    priority_date DATE,
    assigned_to BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patent_number (patent_number),
    INDEX idx_title (title),
    INDEX idx_applicant (applicant),
    INDEX idx_status (status),
    INDEX idx_assigned_to (assigned_to),
    FOREIGN KEY (assigned_to) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审查任务表
CREATE TABLE IF NOT EXISTS review_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patent_id BIGINT NOT NULL,
    task_name VARCHAR(200) NOT NULL,
    description TEXT,
    assigned_by BIGINT NOT NULL,
    assigned_to BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority INT NOT NULL DEFAULT 2,
    deadline DATETIME,
    start_time DATETIME,
    complete_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patent_id (patent_id),
    INDEX idx_assigned_to (assigned_to),
    INDEX idx_assigned_by (assigned_by),
    INDEX idx_status (status),
    FOREIGN KEY (patent_id) REFERENCES patents(id),
    FOREIGN KEY (assigned_by) REFERENCES users(id),
    FOREIGN KEY (assigned_to) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审查意见表
CREATE TABLE IF NOT EXISTS review_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    review_task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    parent_id BIGINT,
    content TEXT NOT NULL,
    comment_type VARCHAR(50),
    is_public BOOLEAN NOT NULL DEFAULT TRUE,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_review_task_id (review_task_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    FOREIGN KEY (review_task_id) REFERENCES review_tasks(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parent_id) REFERENCES review_comments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 专利文件表
CREATE TABLE IF NOT EXISTS patent_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patent_id BIGINT,
    review_task_id BIGINT,
    comment_id BIGINT,
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    description VARCHAR(200),
    uploaded_by BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_patent_id (patent_id),
    INDEX idx_review_task_id (review_task_id),
    INDEX idx_comment_id (comment_id),
    FOREIGN KEY (patent_id) REFERENCES patents(id),
    FOREIGN KEY (review_task_id) REFERENCES review_tasks(id),
    FOREIGN KEY (comment_id) REFERENCES review_comments(id),
    FOREIGN KEY (uploaded_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入初始管理员用户 (密码: admin123)
-- 密码使用BCrypt加密: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E
INSERT INTO users (username, password, real_name, email, phone, role, enabled) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'admin@example.com', '13800138000', 'ADMIN', TRUE),
('reviewer1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张审查员', 'reviewer1@example.com', '13800138001', 'REVIEWER', TRUE),
('reviewer2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李专家', 'reviewer2@example.com', '13800138002', 'EXPERT', TRUE);

-- 插入示例专利数据
INSERT INTO patents (patent_number, title, summary, description, applicant, inventor, patent_type, status, application_date, ipc_number) VALUES
('CN202410000001.1', '一种智能检索方法及系统', '本发明涉及信息检索技术领域，特别是一种智能检索方法及系统。', '本发明的智能检索方法包括：接收用户的检索请求；对检索请求进行语义分析，生成检索关键词；根据检索关键词在专利数据库中进行匹配检索；对检索结果进行排序和筛选；返回优化后的检索结果。', '某科技有限公司', '张三;李四', 'INVENTION', 'REVIEWING', '2024-01-15', 'G06F16/903'),
('CN202420000002.2', '一种新型专利审查辅助装置', '本实用新型涉及专利审查技术领域，公开了一种新型专利审查辅助装置。', '本装置包括：显示单元、输入单元、数据处理单元、通信单元和存储单元。通过优化的数据处理算法，能够显著提高专利审查的效率和准确性。', '某研究院', '王五', 'UTILITY', 'PENDING', '2024-02-20', 'G06Q10/10'),
('CN202430000003.3', '专利审查工作台（智能型）', '本外观设计涉及一种专利审查工作台的造型设计。', '产品用于专利审查人员的日常办公使用。设计要点在于产品的整体形状、配色方案及控制面板布局。', '某设计公司', '赵六', 'DESIGN', 'APPROVED', '2024-03-10', NULL);

-- 插入示例审查任务
INSERT INTO review_tasks (patent_id, task_name, description, assigned_by, assigned_to, status, priority, deadline) VALUES
(1, '审查专利CN202410000001.1', '对该发明专利进行新颖性和创造性审查。', 1, 2, 'IN_PROGRESS', 1, '2024-12-31 18:00:00'),
(2, '审查专利CN202420000002.2', '对该实用新型专利进行初步审查。', 1, 3, 'PENDING', 2, '2025-01-15 18:00:00');
