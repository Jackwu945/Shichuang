package src.main.java.com.cherrysigma.practise.repository;

import src.main.java.com.cherrysigma.practise.model.ClickLog;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 访问日志数据访问层（MongoDB版本）
 * 支持IP限制装饰器所需的访问统计功能
 */
@Repository
public interface ClickLogRepository extends MongoRepository<ClickLog, String> {

    /**
     * 统计指定IP在指定时间后的访问次数
     */
    long countByShortCodeAndIpAddressAndAccessTimeAfter(
            String shortCode,
            String ipAddress,
            LocalDateTime accessTime);

    /**
     * 查询指定短链接的所有访问记录
     */
    List<ClickLog> findByShortCode(String shortCode);

    /**
     * 查询指定时间范围内的访问记录
     */
    List<ClickLog> findByShortCodeAndAccessTimeBetween(
            String shortCode,
            LocalDateTime startTime,
            LocalDateTime endTime);

    /**
     * 统计指定短链接的UV（独立访客数）
     * 使用 MongoDB 聚合查询
     */
    @Aggregation(pipeline = {
            "{ $match: { 'short_code': ?0 } }",
            "{ $group: { _id: '$ip_address' } }",
            "{ $count: 'total' }"
    })
    Long countUniqueVisitors(String shortCode);

    /**
     * 统计指定短链接的PV（页面访问量）
     */
    long countByShortCode(String shortCode);

    /**
     * 查询某个IP的所有访问记录
     */
    List<ClickLog> findByIpAddress(String ipAddress);

    /**
     * 删除指定时间之前的访问日志（定时清理）
     */
    void deleteByAccessTimeBefore(LocalDateTime beforeTime);

    // ============== 成员B扩展的统计方法 ==============

    /**
     * 统计指定时间范围内的PV（页面访问量）
     */
    long countByAccessTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计指定短链接在指定时间范围内的PV
     */
    long countByShortCodeAndAccessTimeBetween(
            String shortCode,
            LocalDateTime startTime,
            LocalDateTime endTime);

    /**
     * 查询指定时间范围内的所有访问记录（按时间降序）
     */
    List<ClickLog> findByAccessTimeBetweenOrderByAccessTimeDesc(
            LocalDateTime startTime,
            LocalDateTime endTime);

    /**
     * 统计指定时间范围内的UV（独立访客数）
     * 使用 MongoDB 聚合查询
     */
    @Aggregation(pipeline = {
            "{ $match: { 'access_time': { $gte: ?0, $lte: ?1 } } }",
            "{ $group: { _id: '$ip_address' } }",
            "{ $count: 'total' }"
    })
    Long countUniqueVisitorsByTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计指定短链接在时间范围内的UV
     */
    @Aggregation(pipeline = {
            "{ $match: { 'short_code': ?0, 'access_time': { $gte: ?1, $lte: ?2 } } }",
            "{ $group: { _id: '$ip_address' } }",
            "{ $count: 'total' }"
    })
    Long countUniqueVisitorsByShortCodeAndTimeBetween(
            String shortCode,
            LocalDateTime startTime,
            LocalDateTime endTime);

    /**
     * 按日期分组统计访问量
     * 返回每天的访问次数
     */
    @Aggregation(pipeline = {
            "{ $match: { 'short_code': ?0 } }",
            "{ $group: { _id: { $dateToString: { format: '%Y-%m-%d', date: '$access_time' } }, count: { $sum: 1 } } }",
            "{ $sort: { '_id': 1 } }"
    })
    List<Map<String, Object>> countByShortCodeGroupByDate(String shortCode);

    /**
     * 按小时分组统计访问量（24小时）
     * 用于实时监控
     */
    @Aggregation(pipeline = {
            "{ $match: { 'short_code': ?0, 'access_time': { $gte: ?1 } } }",
            "{ $group: { _id: { $hour: '$access_time' }, count: { $sum: 1 } } }",
            "{ $sort: { '_id': 1 } }"
    })
    List<Map<String, Object>> countByShortCodeLast24Hours(String shortCode, LocalDateTime startTime);

    /**
     * 统计Top N 访问IP
     */
    @Aggregation(pipeline = {
            "{ $match: { 'short_code': ?0 } }",
            "{ $group: { _id: '$ip_address', count: { $sum: 1 } } }",
            "{ $sort: { 'count': -1 } }",
            "{ $limit: ?1 }"
    })
    List<Map<String, Object>> findTopVisitorsByShortCode(String shortCode, int limit);

    /**
     * 统计访问量最多的短链接（Top N）
     */
    @Aggregation(pipeline = {
            "{ $group: { _id: '$short_code', count: { $sum: 1 } } }",
            "{ $sort: { 'count': -1 } }",
            "{ $limit: ?0 }"
    })
    List<Map<String, Object>> findTopShortLinks(int limit);
}
