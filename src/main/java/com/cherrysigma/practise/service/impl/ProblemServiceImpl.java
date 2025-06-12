package com.cherrysigma.practise.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cherrysigma.practise.entity.Problem;
import com.cherrysigma.practise.dao.ProblemMapper;
import com.cherrysigma.practise.service.ProblemService;
import org.springframework.stereotype.Service;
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
}