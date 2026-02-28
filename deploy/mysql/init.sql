-- -----------------------------------------------------
-- 面向中国算法竞赛环境的微服务 OJ 系统 - 数据库初始化脚本
-- Data Encoding: UTF8MB4
-- Engine: InnoDB
-- -----------------------------------------------------

CREATE DATABASE IF NOT EXISTS `oj_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `oj_platform`;

-- =====================================================
-- 1. 租户、用户与组织架构域 (Tenant, User & Organization Domain)
-- =====================================================

CREATE TABLE IF NOT EXISTS `sys_tenant` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '租户全局唯一标识',
    `name` VARCHAR(100) NOT NULL COMMENT '租户机构名称（如：XX中学）',
    `domain_prefix` VARCHAR(50) NOT NULL UNIQUE COMMENT '专属域名前缀（如：xxschool）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '租户状态（0:停用, 1:正常）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间'
) ENGINE=InnoDB COMMENT='租户表';

CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户全局唯一ID',
    `tenant_id` BIGINT NOT NULL COMMENT '所属租户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希（BCrypt加密）',
    `real_name` VARCHAR(50) NULL COMMENT '用户真实姓名/展示名',
    `email` VARCHAR(100) NULL COMMENT '邮箱',
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色（0:普通选手, 1:教练, 2:系统管理员）',
    `rating` INT NOT NULL DEFAULT 1500 COMMENT '算法能力积分',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态（0:封禁, 1:正常）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    INDEX `idx_tenant_username` (`tenant_id`, `username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB COMMENT='用户基础表';

CREATE TABLE IF NOT EXISTS `biz_class` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    `tenant_id` BIGINT NOT NULL COMMENT '所属租户ID',
    `coach_id` BIGINT NOT NULL COMMENT '负责教练的用户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '班级名称（如：2024级竞赛提高班）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='班级管理表';

CREATE TABLE IF NOT EXISTS `rel_user_class` (
    `user_id` BIGINT NOT NULL COMMENT '选手ID',
    `class_id` BIGINT NOT NULL COMMENT '班级ID',
    `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入班级的时间',
    PRIMARY KEY (`user_id`, `class_id`)
) ENGINE=InnoDB COMMENT='用户班级多对多关联表';


-- =====================================================
-- 2. 核心题库与测评逻辑域 (Problem, Tag & Subtask Domain)
-- =====================================================

CREATE TABLE IF NOT EXISTS `biz_problem` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '题目物理ID',
    `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户ID（0代表系统公共题库，其他为私有）',
    `display_id` VARCHAR(20) NOT NULL COMMENT '外部展示编号（如：P1001）',
    `title` VARCHAR(255) NOT NULL COMMENT '题目主标题',
    `description` TEXT NULL COMMENT '题目背景与描述',
    `io_format` TEXT NULL COMMENT '输入输出格式规范描述',
    `editorial_md` MEDIUMTEXT NULL COMMENT '官方题解讲义',
    `std_code` TEXT NULL COMMENT '标准演示程序代码(STD)',
    `sample_cases` JSON NULL COMMENT '题目界面的样例数据及解释',
    `difficulty` INT NOT NULL DEFAULT 0 COMMENT '难度评定 0~7',
    `time_limit_ms` INT NOT NULL DEFAULT 1000 COMMENT '全局时间限制（毫秒）',
    `memory_limit_kb` INT NOT NULL DEFAULT 262144 COMMENT '全局空间限制（KB）',
    `is_public` TINYINT NOT NULL DEFAULT 1 COMMENT '是否在题库中公开',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='核心题库表';

CREATE TABLE IF NOT EXISTS `biz_tag` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '标签ID',
    `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `type` TINYINT NOT NULL DEFAULT 0 COMMENT '标签类型（0:基础知识点, 1:易错点/认知难点, 2:适用赛制）'
) ENGINE=InnoDB COMMENT='知识点及易错点标签';

CREATE TABLE IF NOT EXISTS `rel_problem_tag` (
    `problem_id` BIGINT NOT NULL COMMENT '题目ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`problem_id`, `tag_id`)
) ENGINE=InnoDB COMMENT='题目与标签映射表';

CREATE TABLE IF NOT EXISTS `biz_subtask` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '子任务ID',
    `problem_id` BIGINT NOT NULL COMMENT '关联的题目ID',
    `score_weight` INT NOT NULL COMMENT '该子任务在题目中占的分值',
    `dependency_id` BIGINT NULL COMMENT '依赖的前置子任务ID（若失败则跳过）'
) ENGINE=InnoDB COMMENT='子任务逻辑表(OI赛制核心)';

CREATE TABLE IF NOT EXISTS `biz_testcase` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '测试点ID',
    `subtask_id` BIGINT NOT NULL COMMENT '所属的子任务',
    `input_file` VARCHAR(255) NOT NULL COMMENT 'OSS内的输入文件对象Key',
    `output_file` VARCHAR(255) NOT NULL COMMENT 'OSS内的标准输出文件对象Key',
    `input_hash` VARCHAR(64) NULL COMMENT '防篡改SHA校验'
) ENGINE=InnoDB COMMENT='测试用例表';


-- =====================================================
-- 3. 日常训练与赛事域 (Training & Contest Domain)
-- =====================================================

CREATE TABLE IF NOT EXISTS `biz_training` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '训练单ID',
    `tenant_id` BIGINT NOT NULL COMMENT '归属租户ID',
    `coach_id` BIGINT NOT NULL COMMENT '布置该任务的教练ID',
    `title` VARCHAR(255) NOT NULL COMMENT '训练单名称',
    `description` TEXT NULL COMMENT '训练要求说明',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='日常训练作业单';

CREATE TABLE IF NOT EXISTS `rel_training_class` (
    `training_id` BIGINT NOT NULL COMMENT '训练单ID',
    `class_id` BIGINT NOT NULL COMMENT '班级ID',
    `assign_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '布置时间',
    PRIMARY KEY (`training_id`, `class_id`)
) ENGINE=InnoDB COMMENT='训练与班级关联表';

CREATE TABLE IF NOT EXISTS `biz_contest` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '赛事ID',
    `tenant_id` BIGINT NOT NULL COMMENT '举办方租户ID',
    `title` VARCHAR(255) NOT NULL COMMENT '赛事名称',
    `rule_type` ENUM('ACM', 'IOI', 'OI') NOT NULL DEFAULT 'OI' COMMENT '赛制严格限定',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `is_blind` TINYINT NOT NULL DEFAULT 0 COMMENT 'OI赛制专属：开启盲交'
) ENGINE=InnoDB COMMENT='赛事生命周期表';

CREATE TABLE IF NOT EXISTS `rel_contest_class` (
    `contest_id` BIGINT NOT NULL COMMENT '赛事ID',
    `class_id` BIGINT NOT NULL COMMENT '授权参加的班级ID',
    PRIMARY KEY (`contest_id`, `class_id`)
) ENGINE=InnoDB COMMENT='赛事与班级关联表';


-- =====================================================
-- 4. 评测日志与判题流转域 (Submission Domain)
-- =====================================================

CREATE TABLE IF NOT EXISTS `biz_submission` (
    `id` VARCHAR(32) PRIMARY KEY COMMENT '提交单号（雪花UUID）',
    `user_id` BIGINT NOT NULL COMMENT '提交代码的用户ID',
    `problem_id` BIGINT NOT NULL COMMENT '对应的题目ID',
    `contest_id` BIGINT NULL COMMENT '关联赛事ID（如有）',
    `language` VARCHAR(20) NOT NULL DEFAULT 'C++14' COMMENT '语言及编译器版本',
    `code_content` TEXT NOT NULL COMMENT '源代码正文',
    `status` VARCHAR(20) NOT NULL DEFAULT 'Pending' COMMENT '全局最终状态',
    `score` INT DEFAULT 0 COMMENT '总评测得分',
    `time_cost_ms` INT DEFAULT 0 COMMENT '最大CPU时间',
    `memory_cost_kb` INT DEFAULT 0 COMMENT '最大物理内存',
    `compiler_msg` TEXT NULL COMMENT 'CE报错展示信息',
    `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    INDEX `idx_user_contest` (`user_id`, `contest_id`),
    INDEX `idx_problem` (`problem_id`)
) ENGINE=InnoDB COMMENT='主评测记录表';

CREATE TABLE IF NOT EXISTS `biz_submission_subtask` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `submission_id` VARCHAR(32) NOT NULL COMMENT '全局主提交单号',
    `subtask_id` BIGINT NOT NULL COMMENT '子任务ID',
    `status` VARCHAR(20) NOT NULL COMMENT '该批次综合判定',
    `score` INT NOT NULL DEFAULT 0 COMMENT '子任务得分'
) ENGINE=InnoDB COMMENT='子任务得分明细';

CREATE TABLE IF NOT EXISTS `biz_submission_case` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `submission_id` VARCHAR(32) NOT NULL COMMENT '全局主提交单号',
    `testcase_id` BIGINT NOT NULL COMMENT '测试点ID',
    `status` VARCHAR(20) NOT NULL COMMENT '单点状态',
    `time_cost_ms` INT NOT NULL DEFAULT 0 COMMENT '单点运行时间',
    `memory_cost_kb` INT NOT NULL DEFAULT 0 COMMENT '单点内存消耗'
) ENGINE=InnoDB COMMENT='微观测试点执行明细';


-- =====================================================
-- 5. AI 学情诊断与推荐域 (AI Diagnostic & Recommendation Domain) [新增功能]
-- =====================================================

CREATE TABLE IF NOT EXISTS `biz_ai_report` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报告分析单ID',
    `user_id` BIGINT NOT NULL COMMENT '被诊断的学生ID',
    `coach_id` BIGINT NULL COMMENT '触发此次分析的教练ID',
    `time_range_start` DATETIME NOT NULL COMMENT '取样分析的起始时间段',
    `time_range_end` DATETIME NOT NULL COMMENT '取样分析的截止时间段',
    `raw_prompt` TEXT NULL COMMENT '向模型发送的核心上下文组合',
    `llm_summary` TEXT NOT NULL COMMENT 'AI 吐出的易错点归因解析',
    `pitfall_tags_json` JSON NULL COMMENT 'AI 鉴定出的标签集合集合(对应biz_tag.id)',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0: 生成中, 1: 成功, 2: API超时失败）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报告生成时间'
) ENGINE=InnoDB COMMENT='AI学情分析与诊断报告';

CREATE TABLE IF NOT EXISTS `rel_report_recommendation` (
    `report_id` BIGINT NOT NULL COMMENT '关联的分析报告ID',
    `problem_id` BIGINT NOT NULL COMMENT '推荐的靶向巩固题目ID',
    `recommend_reason` VARCHAR(255) NULL COMMENT 'AI提出的推荐专属理由',
    PRIMARY KEY (`report_id`, `problem_id`)
) ENGINE=InnoDB COMMENT='AI针对性题目推流映射表';
