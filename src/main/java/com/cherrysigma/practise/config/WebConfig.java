package com.cherrysigma.practise.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 使用 jar 包运行目录下的 uploads 文件夹
        String absolutePath = new File(uploadDir).getAbsolutePath();
        registry.addResourceHandler("/cfg/uploads/**")
                .addResourceLocations("file:" + absolutePath + File.separator);
    }
}
