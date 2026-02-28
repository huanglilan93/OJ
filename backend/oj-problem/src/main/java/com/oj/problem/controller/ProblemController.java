package com.oj.problem.controller;

import com.oj.common.api.Result;
import com.oj.problem.entity.Problem;
import com.oj.problem.service.IProblemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 核心题库表 前端控制器
 */
@RestController
@RequestMapping("/problem")
public class ProblemController {

    @Autowired
    private IProblemService problemService;

    /**
     * 获取全量题目列表
     */
    @GetMapping("/list")
    public Result<List<Problem>> list() {
        return Result.success(problemService.list());
    }

}
