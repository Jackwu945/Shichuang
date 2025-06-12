package com.cherrysigma.practise.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cherrysigma.practise.entity.CodeExecution;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CodeExecutionMapper extends BaseMapper<CodeExecution> {
    // insert
    int insert(CodeExecution codeExecution);
}