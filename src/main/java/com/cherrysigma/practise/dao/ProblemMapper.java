package com.cherrysigma.practise.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cherrysigma.practise.entity.Problem;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface ProblemMapper extends BaseMapper<Problem> {
    List<Problem> selectProblemList(@Param("param") Map<String, Object> param);

    // Add this method
    List<Problem> getAllProblems();
}