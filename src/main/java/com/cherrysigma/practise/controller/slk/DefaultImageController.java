package src.main.java.com.cherrysigma.practise.controller.slk;

import src.main.java.com.cherrysigma.practise.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 默认图片控制器
 * 处理 /images/default/ 路径下的图片请求
 * 从 OSS (R2) 获取默认图片
 */
@RestController
public class DefaultImageController {

    private static final Logger logger = LoggerFactory.getLogger(DefaultImageController.class);

    @Autowired
    private StorageService storageService;

    /**
     * 处理默认图片请求
     * GET /images/default/{filename}
     * 
     * 例如：
     * - /images/default/general.png -> 返回 general.svg
     * - /images/default/recruit.svg -> 返回 recruit.svg
     */
    @GetMapping("/images/default/{filename:.+}")
    public ResponseEntity<byte[]> getDefaultImage(@PathVariable String filename) {
        logger.info("请求默认图片: {}", filename);

        try {
            // 构建 OSS 中的文件路径
            String ossPath = "images/default/" + filename;

            // 如果请求的是.png，尝试转换为.svg
            if (filename.endsWith(".png")) {
                String svgFilename = filename.replace(".png", ".svg");
                String svgPath = "images/default/" + svgFilename;
                logger.debug("将.png请求转换为.svg: {} -> {}", filename, svgFilename);

                try {
                    return loadImageFromOSS(svgPath, svgFilename);
                } catch (Exception e) {
                    logger.warn("加载SVG失败，尝试加载PNG: {}", e.getMessage());
                }
            }

            // 从 OSS 加载图片
            return loadImageFromOSS(ossPath, filename);

        } catch (Exception e) {
            logger.error("从OSS加载图片失败: {}, 错误: {}", filename, e.getMessage());
            return generateDefaultSvg(filename);
        }
    }

    private ResponseEntity<byte[]> loadImageFromOSS(String ossPath, String filename) throws IOException {
        try {
            Resource resource = storageService.loadAsResource(ossPath);

            try (InputStream inputStream = resource.getInputStream()) {
                byte[] imageBytes = StreamUtils.copyToByteArray(inputStream);

                logger.info("成功从OSS加载图片: {}，大小: {} bytes", ossPath, imageBytes.length);

                HttpHeaders headers = new HttpHeaders();
                if (filename.endsWith(".svg")) {
                    headers.setContentType(MediaType.valueOf("image/svg+xml"));
                } else if (filename.endsWith(".png")) {
                    headers.setContentType(MediaType.IMAGE_PNG);
                } else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
                    headers.setContentType(MediaType.IMAGE_JPEG);
                }
                headers.setCacheControl("public, max-age=86400");

                return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
            }
        } catch (Exception e) {
            logger.warn("无法从OSS加载图片: {}, 尝试加载默认图片", ossPath);
            if (!ossPath.contains("general.svg")) {
                return loadImageFromOSS("images/default/general.svg", "general.svg");
            }
            throw e;
        }
    }

    /**
     * 动态生成默认SVG图片（从 OSS 获取模板）
     */
    private ResponseEntity<byte[]> generateDefaultSvg(String filename) {
        logger.info("从OSS获取默认SVG模板: {}", filename);

        // 猜测图片类型
        String type = "general";
        if (filename.contains("recruit")) {
            type = "recruit";
        } else if (filename.contains("activity")) {
            type = "activity";
        }

        try {
            // 从 OSS 获取默认 SVG 模板
            String templatePath = "images/default/templates/" + type + ".svg";
            Resource resource = storageService.loadAsResource(templatePath);

            try (InputStream inputStream = resource.getInputStream()) {
                byte[] svgBytes = StreamUtils.copyToByteArray(inputStream);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.valueOf("image/svg+xml"));
                headers.setCacheControl("public, max-age=3600");

                return new ResponseEntity<>(svgBytes, headers, HttpStatus.OK);
            }

        } catch (Exception e) {
            logger.error("从OSS获取默认SVG模板失败: {}, 返回备用SVG", type, e);

            // 备用的简单 SVG
            String fallbackSvg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200">
                    <rect width="200" height="200" fill="#f0f0f0"/>
                    <text x="50%" y="50%" text-anchor="middle" dy=".3em" font-size="16" fill="#666">
                        Default %s
                    </text>
                </svg>
                """.formatted(type);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.valueOf("image/svg+xml"));
            headers.setCacheControl("public, max-age=3600");

            return new ResponseEntity<>(fallbackSvg.getBytes(StandardCharsets.UTF_8), headers, HttpStatus.OK);
        }
    }
}
