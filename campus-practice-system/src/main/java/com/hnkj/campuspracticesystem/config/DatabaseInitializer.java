package com.hnkj.campuspracticesystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 数据库初始化类，用于创建必要的表
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始初始化数据库表...");
        
        // 创建学生项目进度表
        createProjectProgressTable();
        
        // 创建聊天消息表
        createChatMessageTable();
        
        // 创建学分申请表
        createCreditApplicationTable();
        
        // 创建学分记录表
        createCreditRecordTable();
        
        // 创建信用分申请表
        createCreditScoreApplicationTable();
        
        // 创建信用分记录表
        createCreditScoreRecordTable();
        
        // 创建企业表
        createEnterpriseTable();
        
        // 创建企业举报表
        createEnterpriseReportTable();
        
        // 创建评价表
        createEvaluationTable();
        
        // 为学生表添加缺失字段
        addStudentTableColumns();
        
        System.out.println("数据库表初始化完成");
    }

    /**
     * 创建学生项目进度表
     */
    private void createProjectProgressTable() {
        // 先删除表，确保重新创建
        jdbcTemplate.execute("DROP TABLE IF EXISTS `t_project_progress`");
        System.out.println("成功删除旧表");
        
        String createTableSQL = "CREATE TABLE `t_project_progress` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`project_id` bigint NOT NULL COMMENT '项目ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`progress` varchar(500) DEFAULT NULL COMMENT '进度描述'," +
                "`progress_percentage` int DEFAULT NULL COMMENT '进度百分比(0-100)'," +
                "`status` int DEFAULT NULL COMMENT '状态：0-未开始，1-进行中，2-已完成，3-暂停'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "`update_time` datetime DEFAULT NULL COMMENT '更新时间'," +
                "`last_update_time` datetime DEFAULT NULL COMMENT '最后更新时间'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_project_student` (`project_id`,`student_id`) COMMENT '项目ID和学生ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生项目进度表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建学生项目进度表 t_project_progress");
            
            // 添加缺失的字段（如果表已存在但缺少字段）
            addMissingColumns();
            
        } catch (Exception e) {
            System.out.println("创建学生项目进度表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 添加缺失的字段
     */
    private void addMissingColumns() {
        try {
            // MySQL不支持IF NOT EXISTS，使用try-catch方式添加字段
            try {
                jdbcTemplate.execute("ALTER TABLE t_project_progress ADD COLUMN update_time datetime DEFAULT NULL COMMENT '更新时间'");
                System.out.println("成功添加update_time字段");
            } catch (Exception e) {
                System.out.println("update_time字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE t_project_progress ADD COLUMN create_time datetime DEFAULT NULL COMMENT '创建时间'");
                System.out.println("成功添加create_time字段");
            } catch (Exception e) {
                System.out.println("create_time字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE t_project_progress ADD COLUMN last_update_time datetime DEFAULT NULL COMMENT '最后更新时间'");
                System.out.println("成功添加last_update_time字段");
            } catch (Exception e) {
                System.out.println("last_update_time字段已存在，跳过");
            }
            
            try {
                // 删除可能存在的唯一约束
                jdbcTemplate.execute("ALTER TABLE t_project_progress DROP INDEX IF EXISTS uk_project_student");
                System.out.println("成功删除唯一约束");
            } catch (Exception e) {
                System.out.println("唯一约束不存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE t_project_progress ADD INDEX idx_project_student (project_id, student_id)");
                System.out.println("成功添加索引");
            } catch (Exception e) {
                System.out.println("索引已存在，跳过");
            }
            
            System.out.println("成功处理缺失字段");
        } catch (Exception e) {
            System.out.println("添加缺失字段失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建聊天消息表
     */
    private void createChatMessageTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `t_chat_message` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`project_id` bigint NOT NULL COMMENT '项目ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`sender_type` varchar(20) NOT NULL COMMENT '发送者类型：student或enterprise'," +
                "`content` varchar(1000) NOT NULL COMMENT '消息内容'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_project_student` (`project_id`,`student_id`) COMMENT '项目ID和学生ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建聊天消息表 t_chat_message");
        } catch (Exception e) {
            System.out.println("创建聊天消息表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建学分申请表
     */
    private void createCreditApplicationTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `t_credit_application` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`project_id` bigint NOT NULL COMMENT '项目ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`enterprise_id` bigint NOT NULL COMMENT '企业ID'," +
                "`credit_amount` int NOT NULL COMMENT '申请学分数量'," +
                "`reason` varchar(500) NOT NULL COMMENT '申请理由'," +
                "`status` int DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "`audit_time` datetime DEFAULT NULL COMMENT '审核时间'," +
                "`audit_reason` varchar(500) DEFAULT NULL COMMENT '审核意见'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_project_student` (`project_id`,`student_id`) COMMENT '项目ID和学生ID索引'," +
                "INDEX `idx_enterprise_status` (`enterprise_id`,`status`) COMMENT '企业ID和状态索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学分申请表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建学分申请表 t_credit_application");
        } catch (Exception e) {
            System.out.println("创建学分申请表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建学分记录表
     */
    private void createCreditRecordTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `t_credit_record` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`project_id` bigint NOT NULL COMMENT '项目ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`credit_amount` int NOT NULL COMMENT '学分数量'," +
                "`source` varchar(200) NOT NULL COMMENT '学分来源'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "`audit_time` datetime DEFAULT NULL COMMENT '审核时间'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_student` (`student_id`) COMMENT '学生ID索引'," +
                "INDEX `idx_project` (`project_id`) COMMENT '项目ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学分记录表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            // 添加audit_time字段（如果表已存在）
            try {
                jdbcTemplate.execute("ALTER TABLE `t_credit_record` ADD COLUMN `audit_time` datetime DEFAULT NULL COMMENT '审核时间'");
            } catch (Exception e) {
                // 字段已存在，忽略异常
            }
            System.out.println("成功创建学分记录表 t_credit_record");
        } catch (Exception e) {
            System.out.println("创建学分记录表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 为学生表添加缺失的字段
     */
    private void addStudentTableColumns() {
        try {
            // 为student表添加缺失的字段
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN school varchar(200) DEFAULT NULL COMMENT '学校'");
                System.out.println("成功添加school字段");
            } catch (Exception e) {
                System.out.println("school字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN age int DEFAULT NULL COMMENT '年龄'");
                System.out.println("成功添加age字段");
            } catch (Exception e) {
                System.out.println("age字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN graduation_year int DEFAULT NULL COMMENT '毕业年份'");
                System.out.println("成功添加graduation_year字段");
            } catch (Exception e) {
                System.out.println("graduation_year字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN personal_advantages varchar(1000) DEFAULT NULL COMMENT '个人优势'");
                System.out.println("成功添加personal_advantages字段");
            } catch (Exception e) {
                System.out.println("personal_advantages字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN career_expectation varchar(1000) DEFAULT NULL COMMENT '求职期望'");
                System.out.println("成功添加career_expectation字段");
            } catch (Exception e) {
                System.out.println("career_expectation字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN project_experience varchar(2000) DEFAULT NULL COMMENT '项目经历'");
                System.out.println("成功添加project_experience字段");
            } catch (Exception e) {
                System.out.println("project_experience字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN campus_experience varchar(2000) DEFAULT NULL COMMENT '校园经历'");
                System.out.println("成功添加campus_experience字段");
            } catch (Exception e) {
                System.out.println("campus_experience字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN certificates varchar(2000) DEFAULT NULL COMMENT '资格证书'");
                System.out.println("成功添加certificates字段");
            } catch (Exception e) {
                System.out.println("certificates字段已存在，跳过");
            }
            
            try {
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN credit_score int DEFAULT 95 COMMENT '信用分指数，初始值95，满额100'");
                System.out.println("成功添加credit_score字段");
            } catch (Exception e) {
                System.out.println("credit_score字段已存在，跳过");
            }
            
            System.out.println("成功为学生表添加缺失字段");
            
            // 插入测试学生数据
            try {
                // 先删除可能存在的ID为1的学生记录
                jdbcTemplate.execute("DELETE FROM student WHERE id = 1");
                
                // 插入ID为1的学生记录
                String insertSQL = "INSERT INTO student (id, name, major, school, age, graduation_year, personal_advantages, career_expectation, project_experience, campus_experience, certificates, credit_score) " +
                        "VALUES (1, '张三', '计算机科学', '北京大学', 22, 2025, '编程能力强，学习能力好', '希望从事软件开发工作', '参与过多个Java项目开发', '担任学生会主席', '英语六级、计算机二级', 95)";
                jdbcTemplate.execute(insertSQL);
                System.out.println("成功插入学生测试数据（ID=1）");
            } catch (Exception e) {
                System.out.println("插入学生测试数据失败: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            System.out.println("为学生表添加缺失字段失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建信用分申请表
     */
    private void createCreditScoreApplicationTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `t_credit_score_application` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`project_id` bigint DEFAULT NULL COMMENT '项目ID'," +
                "`apply_reason` varchar(1000) NOT NULL COMMENT '申请理由'," +
                "`images` varchar(2000) DEFAULT NULL COMMENT '上传的图片URL，JSON格式'," +
                "`status` int DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "`audit_time` datetime DEFAULT NULL COMMENT '审核时间'," +
                "`audit_reason` varchar(500) DEFAULT NULL COMMENT '审核意见'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_student_status` (`student_id`,`status`) COMMENT '学生ID和状态索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用分申请表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建信用分申请表 t_credit_score_application");
            
            // 为已存在的表添加缺失字段
            try {
                jdbcTemplate.execute("ALTER TABLE t_credit_score_application ADD COLUMN images varchar(2000) DEFAULT NULL COMMENT '上传的图片URL，JSON格式'");
                System.out.println("成功为信用分申请表添加images字段");
            } catch (Exception e) {
                System.out.println("images字段已存在，跳过");
            }
            
        } catch (Exception e) {
            System.out.println("创建信用分申请表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建信用分记录表
     */
    private void createCreditScoreRecordTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `t_credit_score_record` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`score_change` int NOT NULL COMMENT '分数变化（正数增加，负数减少）'," +
                "`reason` varchar(500) NOT NULL COMMENT '变化原因'," +
                "`source` varchar(200) NOT NULL COMMENT '来源（企业项目、志愿活动、信用分恢复）'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_student` (`student_id`) COMMENT '学生ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用分记录表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建信用分记录表 t_credit_score_record");
        } catch (Exception e) {
            System.out.println("创建信用分记录表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建企业表
     */
    private void createEnterpriseTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `enterprise` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`name` varchar(200) NOT NULL COMMENT '企业名称'," +
                "`work_time` varchar(100) DEFAULT NULL COMMENT '上班时间'," +
                "`work_days` varchar(50) DEFAULT NULL COMMENT '一周工作几天'," +
                "`address` varchar(500) DEFAULT NULL COMMENT '公司地址'," +
                "`introduction` varchar(2000) DEFAULT NULL COMMENT '公司介绍'," +
                "`business_scope` varchar(2000) DEFAULT NULL COMMENT '主营业务'," +
                "`full_name` varchar(300) DEFAULT NULL COMMENT '公司全称'," +
                "`legal_representative` varchar(100) DEFAULT NULL COMMENT '法定代表人'," +
                "`registered_capital` varchar(100) DEFAULT NULL COMMENT '注册资本'," +
                "`establishment_date` date DEFAULT NULL COMMENT '成立日期'," +
                "`credit_score` int DEFAULT 95 COMMENT '信用分'," +
                "PRIMARY KEY (`id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业信息表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            // 添加credit_score字段（如果表已存在）
            try {
                jdbcTemplate.execute("ALTER TABLE `enterprise` ADD COLUMN `credit_score` int DEFAULT 95 COMMENT '信用分'");
            } catch (Exception e) {
                // 字段已存在，忽略异常
            }
            System.out.println("成功创建企业表 enterprise");
            
            // 插入测试数据
            try {
                // 先删除可能存在的ID为101的记录
                jdbcTemplate.execute("DELETE FROM enterprise WHERE id = 101");
                
                // 插入ID为101的企业记录
                String insertSQL = "INSERT INTO enterprise (id, name, work_time, work_days, address, introduction, business_scope, full_name, legal_representative, registered_capital, establishment_date, credit_score) " +
                        "VALUES (101, '测试企业', '9:00-18:00', '周一至周五', '北京市海淀区中关村', '这是一家测试企业', '软件开发、技术咨询', '北京测试科技有限公司', '张三', '1000万', '2020-01-01', 95)";
                jdbcTemplate.execute(insertSQL);
                System.out.println("成功插入企业测试数据（ID=101）");
            } catch (Exception e) {
                System.out.println("插入企业测试数据失败: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            System.out.println("创建企业表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建企业举报表
     */
    private void createEnterpriseReportTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `enterprise_report` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`enterprise_id` bigint NOT NULL COMMENT '企业ID'," +
                "`student_id` bigint NOT NULL COMMENT '学生ID'," +
                "`report_reason` varchar(1000) NOT NULL COMMENT '举报理由'," +
                "`images` varchar(2000) DEFAULT NULL COMMENT '上传的图片URL列表（逗号分隔）'," +
                "`status` int DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝'," +
                "`audit_remark` varchar(500) DEFAULT NULL COMMENT '审核意见'," +
                "`deduct_score` int DEFAULT NULL COMMENT '扣减信用分数量'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "`audit_time` datetime DEFAULT NULL COMMENT '审核时间'," +
                "`admin_id` bigint DEFAULT NULL COMMENT '审核管理员ID'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_enterprise_status` (`enterprise_id`,`status`) COMMENT '企业ID和状态索引'," +
                "INDEX `idx_student` (`student_id`) COMMENT '学生ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业举报表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建企业举报表 enterprise_report");
        } catch (Exception e) {
            System.out.println("创建企业举报表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建评价表
     */
    private void createEvaluationTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `evaluation` (" +
                "`id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`type` int NOT NULL COMMENT '评价类型：1-企业评价学生，2-学生评价企业'," +
                "`score` int NOT NULL COMMENT '评分（1-5分）'," +
                "`content` varchar(1000) NOT NULL COMMENT '评价内容'," +
                "`evaluator_id` bigint NOT NULL COMMENT '评价者ID'," +
                "`evaluated_id` bigint NOT NULL COMMENT '被评价者ID'," +
                "`project_id` bigint NOT NULL COMMENT '项目ID'," +
                "`create_time` datetime DEFAULT NULL COMMENT '创建时间'," +
                "PRIMARY KEY (`id`)," +
                "INDEX `idx_project_type` (`project_id`,`type`) COMMENT '项目ID和评价类型索引'," +
                "INDEX `idx_evaluator` (`evaluator_id`) COMMENT '评价者ID索引'," +
                "INDEX `idx_evaluated` (`evaluated_id`) COMMENT '被评价者ID索引'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表'";

        try {
            jdbcTemplate.execute(createTableSQL);
            System.out.println("成功创建评价表 evaluation");
        } catch (Exception e) {
            System.out.println("创建评价表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
