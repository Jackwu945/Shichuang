package src.main.java.com.cherrysigma.practise.service;

import com.baomidou.mybatisplus.extension.service.IService;
import src.main.java.com.cherrysigma.practise.entity.Problem;

import java.util.List;
import java.util.Map;

public interface ProblemService extends IService<Problem> {
    List<Problem> listByCondition(Map<String, Object> params);
    List<Problem> getAll();
    List<Problem> getProblemsByCourse(Long courseId);
    List<Problem> getProblemsByTeacher(Long teacherId);
    List<Map<String, Object>> getProblemWithDetails();
    Integer countProblemsByCourse(Long courseId);
    Integer countProblemsByTeacher(Long teacherId);
}