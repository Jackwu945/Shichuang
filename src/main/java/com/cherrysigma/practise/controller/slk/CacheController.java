package src.main.java.com.cherrysigma.practise.controller.slk;

import src.main.java.com.cherrysigma.practise.dto.slk.ApiResponse;
import com.cherrysigma.practise.service.slk.redirect.SimpleRedirectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 缓存管理控制器
 *
 * 职责：
 * 1. 提供缓存预热接口
 * 2. 提供缓存失效接口
 *
 * 当前直接复用 SimpleRedirectService 暴露的缓存能力
 */
@RestController
@RequestMapping("/api/cache")
public class CacheController {

    private static final Logger logger = LoggerFactory.getLogger(CacheController.class);

    @Autowired
    private SimpleRedirectService redirectService;

    /**
     * 预热缓存
     * POST /api/cache/warmup/{shortCode}
     */
    @PostMapping("/warmup/{shortCode}")
    public ApiResponse<Void> warmUpCache(@PathVariable String shortCode) {
        try {
            redirectService.warmUpCache(shortCode);
            logger.info("预热缓存成功: shortCode={}", shortCode);
            return ApiResponse.success();
        } catch (Exception e) {
            logger.error("预热缓存失败: shortCode={}, 异常={}", shortCode, e.getMessage());
            return ApiResponse.error("预热缓存失败: " + e.getMessage());
        }
    }

    /**
     * 使缓存失效
     * DELETE /api/cache/{shortCode}
     */
    @DeleteMapping("/{shortCode}")
    public ApiResponse<Void> invalidateCache(@PathVariable String shortCode) {
        try {
            redirectService.invalidateCache(shortCode);
            logger.info("使缓存失效成功: shortCode={}", shortCode);
            return ApiResponse.success();
        } catch (Exception e) {
            logger.error("使缓存失效失败: shortCode={}, 异常={}", shortCode, e.getMessage());
            return ApiResponse.error("使缓存失效失败: " + e.getMessage());
        }
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        logger.error("缓存管理异常: {}", e.getMessage(), e);
        return ApiResponse.error(500, "缓存操作失败，请稍后再试");
    }
}
