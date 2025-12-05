package src.main.java.com.cherrysigma.practise.facade;

import src.main.java.com.cherrysigma.practise.model.ClickLog;
import src.main.java.com.cherrysigma.practise.model.Link;
import src.main.java.com.cherrysigma.practise.repository.ClickLogRepository;
import src.main.java.com.cherrysigma.practise.repository.LinkRepository;
import com.cherrysigma.practise.service.slk.redirect.StatisticsService;
import com.cherrysigma.practise.service.slk.redirect.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计数据外观类（外观模式 - Facade）
 *
 * 职责：
 * 1. 封装统计相关的复杂业务逻辑
 * 2. 整合 StatisticsService、Repository 和 Redis 缓存
 * 3. 提供统一的统计数据查询接口
 * 4. 处理软删除链接的数据访问控制
 */
@Service
public class StatisticsFacade {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ClickLogRepository clickLogRepository;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "shortlink:";

    /**
     * 获取基础统计数据（PV/UV）
     */
    public ClickStatDTO getBasicStats(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.getBasicStats(shortCode);
    }

    /**
     * 获取7日访问趋势
     */
    public List<TrendStatDTO> get7DaysTrend(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.get7DaysTrend(shortCode);
    }

    /**
     * 获取30日访问趋势
     */
    public List<TrendStatDTO> get30DaysTrend(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.get30DaysTrend(shortCode);
    }

    /**
     * 获取浏览器统计
     */
    public List<UserAgentStatDTO> getBrowserStats(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.getBrowserStats(shortCode);
    }

    /**
     * 获取操作系统统计
     */
    public List<UserAgentStatDTO> getOsStats(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.getOsStats(shortCode);
    }

    /**
     * 获取来源统计
     */
    public List<RefererStatDTO> getRefererStats(String shortCode) {
        validateLinkActive(shortCode);
        return statisticsService.getRefererStats(shortCode);
    }

    /**
     * 查询短链接的综合统计信息
     */
    public LinkStatistics getLinkStatistics(String shortCode) {
        validateLinkActive(shortCode);

        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("短链接不存在"));

        // 从 Redis 获取实时访问计数
        Long accessCount = getAccessCountFromRedis(shortCode);
        if (accessCount == null) {
            accessCount = link.getAccessCount();
        }

        // 统计 UV（独立访客数）
        Long uv = clickLogRepository.countUniqueVisitors(shortCode);
        if (uv == null) {
            uv = 0L;
        }

        // 统计 PV（页面访问量）
        long pv = clickLogRepository.countByShortCode(shortCode);

        return new LinkStatistics(shortCode, accessCount, pv, uv);
    }

    /**
     * 查询访问日志
     */
    public List<ClickLog> getAccessLogs(String shortCode, LocalDateTime startTime, LocalDateTime endTime) {
        validateLinkActive(shortCode);

        if (startTime != null && endTime != null) {
            return clickLogRepository.findByShortCodeAndAccessTimeBetween(shortCode, startTime, endTime);
        }
        return clickLogRepository.findByShortCode(shortCode);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 验证短链接是否激活（未被软删除）
     */
    private void validateLinkActive(String shortCode) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("短链接不存在"));

        if (!link.isActive()) {
            throw new RuntimeException("短链接已失效，无法查看统计数据");
        }
    }

    /**
     * 从 Redis 获取访问计数
     */
    private Long getAccessCountFromRedis(String shortCode) {
        if (redisTemplate != null) {
            String key = CACHE_KEY_PREFIX + "count:" + shortCode;
            Object count = redisTemplate.opsForValue().get(key);
            return count != null ? Long.parseLong(count.toString()) : null;
        }
        return null;
    }

    /**
     * 统计信息内部类
     */
    public static class LinkStatistics {
        private String shortCode;
        private Long accessCount;  // 总访问次数
        private Long pv;           // 页面浏览量
        private Long uv;           // 独立访客数

        public LinkStatistics(String shortCode, Long accessCount, Long pv, Long uv) {
            this.shortCode = shortCode;
            this.accessCount = accessCount;
            this.pv = pv;
            this.uv = uv;
        }

        // Getters
        public String getShortCode() { return shortCode; }
        public Long getAccessCount() { return accessCount; }
        public Long getPv() { return pv; }
        public Long getUv() { return uv; }
    }
}

