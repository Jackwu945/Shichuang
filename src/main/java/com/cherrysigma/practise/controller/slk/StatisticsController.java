package src.main.java.com.cherrysigma.practise.controller.slk;

import src.main.java.com.cherrysigma.practise.dto.slk.ApiResponse;
import src.main.java.com.cherrysigma.practise.facade.StatisticsFacade;
import com.cherrysigma.practise.service.slk.redirect.dto.ClickStatDTO;
import com.cherrysigma.practise.service.slk.redirect.dto.RefererStatDTO;
import com.cherrysigma.practise.service.slk.redirect.dto.TrendStatDTO;
import com.cherrysigma.practise.service.slk.redirect.dto.UserAgentStatDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsController.class);

    @Autowired
    private StatisticsFacade statisticsFacade;

    /**
     * 获取基础统计数据
     * GET /api/stats/{shortCode}
     */
    @GetMapping("/{shortCode}")
    public ApiResponse<ClickStatDTO> getBasicStats(@PathVariable String shortCode) {
        try {
            ClickStatDTO stats = statisticsFacade.getBasicStats(shortCode);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            logger.error("获取基础统计失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取7天访问趋势
     * GET /api/stats/{shortCode}/trend/7days
     */
    @GetMapping("/{shortCode}/trend/7days")
    public ApiResponse<List<TrendStatDTO>> get7DaysTrend(@PathVariable String shortCode) {
        try {
            List<TrendStatDTO> trend = statisticsFacade.get7DaysTrend(shortCode);
            return ApiResponse.success(trend);
        } catch (Exception e) {
            logger.error("获取7天趋势失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取30天访问趋势
     * GET /api/stats/{shortCode}/trend/30days
     */
    @GetMapping("/{shortCode}/trend/30days")
    public ApiResponse<List<TrendStatDTO>> get30DaysTrend(@PathVariable String shortCode) {
        try {
            List<TrendStatDTO> trend = statisticsFacade.get30DaysTrend(shortCode);
            return ApiResponse.success(trend);
        } catch (Exception e) {
            logger.error("获取30天趋势失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取浏览器统计
     * GET /api/stats/{shortCode}/browser
     */
    @GetMapping("/{shortCode}/browser")
    public ApiResponse<List<UserAgentStatDTO>> getBrowserStats(@PathVariable String shortCode) {
        try {
            List<UserAgentStatDTO> stats = statisticsFacade.getBrowserStats(shortCode);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            logger.error("获取浏览器统计失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取操作系统统计
     * GET /api/stats/{shortCode}/os
     */
    @GetMapping("/{shortCode}/os")
    public ApiResponse<List<UserAgentStatDTO>> getOsStats(@PathVariable String shortCode) {
        try {
            List<UserAgentStatDTO> stats = statisticsFacade.getOsStats(shortCode);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            logger.error("获取操作系统统计失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取来源统计
     * GET /api/stats/{shortCode}/referer
     */
    @GetMapping("/{shortCode}/referer")
    public ApiResponse<List<RefererStatDTO>> getRefererStats(@PathVariable String shortCode) {
        try {
            List<RefererStatDTO> stats = statisticsFacade.getRefererStats(shortCode);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            logger.error("获取来源统计失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
}
