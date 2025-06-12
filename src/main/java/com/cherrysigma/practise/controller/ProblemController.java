package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.vo.ApiResponse;
import com.cherrysigma.practise.entity.Problem;
import com.cherrysigma.practise.service.ProblemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
@CrossOrigin(origins = "*")
public class ProblemController {

    @Autowired
    private ProblemService problemService;

    @GetMapping
    public ApiResponse<List<Problem>> getAllProblems() {
        List<Problem> problems = null;
        try {
            problems = problemService.getAll();
        } catch (Exception e) {
            // print stacker trace for debugging
            e.printStackTrace();
        }
        return ApiResponse.success(problems);
    }

    @GetMapping("/{id}")
    public ApiResponse<Problem> getProblemById(@PathVariable Long id) {
        Problem problem = problemService.getById(id);
        if (problem == null) {
            return ApiResponse.error(404, "题目不存在");
        }
        return ApiResponse.success(problem);
    }

    @PostMapping
    public ApiResponse<Problem> createProblem(@RequestBody Problem problem) {
        boolean success = problemService.save(problem);
        if (success) {
            return ApiResponse.success("题目创建成功", problem);
        } else {
            return ApiResponse.error("题目创建失败");
        }
    }
}