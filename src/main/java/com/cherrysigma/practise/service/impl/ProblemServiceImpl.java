package src.main.java.com.cherrysigma.practise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import src.main.java.com.cherrysigma.practise.entity.Problem;
import src.main.java.com.cherrysigma.practise.dao.ProblemMapper;
import src.main.java.com.cherrysigma.practise.service.ProblemService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.Map;

@Service
public class ProblemServiceImpl extends ServiceImpl<ProblemMapper, Problem> implements ProblemService {

    @Override
    public List<Problem> listByCondition(Map<String, Object> params) {
        return baseMapper.selectProblemList(params);
    }

    @Override
    public List<Problem> getAll() {
        return baseMapper.getAllProblems();
    }

    @Override
    public List<Problem> getProblemsByCourse(Long courseId) {
        return baseMapper.getProblemsByCourseId(courseId);
    }

    @Override
    public List<Problem> getProblemsByTeacher(Long teacherId) {
        return baseMapper.getProblemsByTeacherId(teacherId);
    }

    @Override
    public List<Map<String, Object>> getProblemWithDetails() {
        return baseMapper.getProblemWithDetails();
    }

    @Override
    public Integer countProblemsByCourse(Long courseId) {
        return baseMapper.countProblemsByCourse(courseId);
    }

    @Override
    public Integer countProblemsByTeacher(Long teacherId) {
        return baseMapper.countProblemsByTeacher(teacherId);
    }
}