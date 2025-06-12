package com.cherrysigma.practise.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cherrysigma.practise.entity.Problem;
import com.cherrysigma.practise.dao.ProblemMapper;
import org.springframework.stereotype.Service;

@Service
public class ProblemServiceImpl extends ServiceImpl<ProblemMapper, Problem> implements ProblemService {
}