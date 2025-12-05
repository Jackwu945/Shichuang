package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.dto.ProblemDTO;
import src.main.java.com.cherrysigma.practise.entity.Problem;
import src.main.java.com.cherrysigma.practise.service.ProblemService;
import src.main.java.com.cherrysigma.practise.vo.ApiResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/problems")
@CrossOrigin(origins = "*")
public class ProblemController {

    @Autowired
    private ProblemService problemService;

    @GetMapping
    public ApiResponse<List<Problem>> getAllProblems() {
        try {
            List<Problem> problems = problemService.getAll();
            return ApiResponse.success(problems);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取题目列表失败");
        }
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
    public ApiResponse<Problem> createProblem(@RequestBody ProblemDTO problemDTO) {
        try {
            System.out.println("接收到的 ProblemDTO: " + problemDTO);
            System.out.println("examples 类型: " + (problemDTO.getExamplesRaw() != null ? problemDTO.getExamplesRaw().getClass() : "null"));

            // 将 DTO 转换为 Entity
            Problem problem = new Problem();
            BeanUtils.copyProperties(problemDTO, problem);
            // 设置 examples 字段（处理数组或字符串）
            problem.setExamples(problemDTO.getExamples());

            System.out.println("转换后的 Problem: " + problem);

            boolean success = problemService.save(problem);
            if (success) {
                return ApiResponse.success("题目创建成功", problem);
            } else {
                return ApiResponse.error("题目创建失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("题目创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Problem> updateProblem(@PathVariable Long id, @RequestBody Problem problem) {
        try {
            problem.setId(id);
            boolean success = problemService.updateById(problem);
            if (success) {
                return ApiResponse.success("题目更新成功", problem);
            } else {
                return ApiResponse.error("题目更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("题目更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProblem(@PathVariable Long id) {
        try {
            boolean success = problemService.removeById(id);
            if (success) {
                return ApiResponse.success("题目删除成功", null);
            } else {
                return ApiResponse.error("题目删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("题目删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/course/{courseId}")
    public ApiResponse<List<Problem>> getProblemsByCourse(@PathVariable Long courseId) {
        try {
            System.out.println("Fetching problems for course ID: " + courseId);
            List<Problem> problems = problemService.getProblemsByCourse(courseId);
            System.out.println("Found " + problems.size() + " problems for course ID: " + courseId);

            if (problems.isEmpty()) {
                System.out.println("Warning: No problems found for course ID: " + courseId);
            }

            return ApiResponse.success(problems);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error fetching problems for course ID " + courseId + ": " + e.getMessage());
            return ApiResponse.error("获取课程题目失败: " + e.getMessage());
        }
    }

    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<Problem>> getProblemsByTeacher(@PathVariable Long teacherId) {
        try {
            List<Problem> problems = problemService.getProblemsByTeacher(teacherId);
            return ApiResponse.success(problems);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取教师题目失败: " + e.getMessage());
        }
    }

    @GetMapping("/details")
    public ApiResponse<List<Map<String, Object>>> getProblemWithDetails() {
        try {
            List<Map<String, Object>> problems = problemService.getProblemWithDetails();
            return ApiResponse.success(problems);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取题目详情失败: " + e.getMessage());
        }
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getProblemsStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            long totalProblems = problemService.count();
            stats.put("totalProblems", totalProblems);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取题目统计失败: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ApiResponse<List<Problem>> searchProblems(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long teacherId) {

        Map<String, Object> params = new HashMap<>();
        if (title != null && !title.isEmpty()) params.put("title", title);
        if (difficulty != null && !difficulty.isEmpty()) params.put("difficulty", difficulty);
        if (courseId != null) params.put("courseId", courseId);
        if (teacherId != null) params.put("teacherId", teacherId);

        try {
            List<Problem> problems = problemService.listByCondition(params);
            return ApiResponse.success(problems);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("搜索题目失败: " + e.getMessage());
        }
    }
}