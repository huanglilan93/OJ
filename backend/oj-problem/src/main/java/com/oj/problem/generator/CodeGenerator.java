package com.oj.problem.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.Collections;

public class CodeGenerator {
    public static void main(String[] args) {
        // 确保本文件路径不要修改以防跨平台分隔符问题，建议写死工程绝对路径或直接指向 target path
        String projectPath = "d:/OJ/backend/oj-problem";

        FastAutoGenerator.create("jdbc:mysql://localhost:3306/oj_platform?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai", "root", "oj_root_password")
                .globalConfig(builder -> {
                    builder.author("DrLan") // 设置作者
                            .enableSwagger() // 开启 swagger 模式
                            .dateType(DateType.TIME_PACK) // 时间策略
                            .commentDate("yyyy-MM-dd") // 注释日期
                            .outputDir(projectPath + "/src/main/java"); // 指定输出目录
                })
                .packageConfig(builder -> {
                    builder.parent("com.oj.problem") // 设置父包名
                            .entity("entity")
                            .mapper("mapper")
                            .service("service")
                            .serviceImpl("service.impl")
                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml, projectPath + "/src/main/resources/mapper")); // 设置mapperXml生成路径
                })
                .strategyConfig(builder -> {
                    // 需要生成的题目、AI 诊断报告、标签流转相关的底表
                    builder.addInclude("biz_problem", "biz_subtask", "biz_testcase", "biz_tag", "rel_problem_tag", "biz_ai_report", "rel_report_recommendation") 
                            .addTablePrefix("biz_", "rel_") // 设置过滤表前缀
                            .entityBuilder()
                            .enableLombok() // 开启 lombok 模型
                            .enableTableFieldAnnotation() // 开启字段注解
                            .controllerBuilder()
                            .enableRestStyle(); // 开启驼峰转连字符
                })
                .templateEngine(new VelocityTemplateEngine()) // 使用 Velocity 引擎
                .execute();
    }
}
