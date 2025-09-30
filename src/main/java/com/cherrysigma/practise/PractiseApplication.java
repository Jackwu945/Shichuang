package com.cherrysigma.practise;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
@MapperScan("com.cherrysigma.practise.dao")
public class PractiseApplication {
    public static void main(String[] args) {
        // 创建上传目录
        new File("./uploads").mkdirs();
        SpringApplication.run(PractiseApplication.class, args);

    }
}
