package src.main.java.com.cherrysigma.practise.repository;

import src.main.java.com.cherrysigma.practise.model.Link;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 短链接数据访问层
 * 支持装饰器模式所需的各种查询和更新操作
 */
@Repository
public interface LinkRepository extends MongoRepository<Link, Long> {

    /**
     * 根据短链接编码查询（装饰器核心方法）
     * 用于验证短链接是否存在、获取配置信息（密码、IP限制等）
     *
     * @param shortCode 短链接编码
     * @return Optional<Link> 短链接实体
     */
    Optional<Link> findByShortCode(String shortCode);

    /**
     * 检查短链接编码是否已存在
     * 用于创建短链接时避免重复
     *
     * @param shortCode 短链接编码
     * @return true表示存在，false表示不存在
     */
    boolean existsByShortCode(String shortCode);

    /**
     * 查询指定状态的短链接列表
     * status: 1=正常 0=禁用 2=过期
     *
     * @param status 状态值
     * @return 短链接列表
     */
    List<Link> findByStatus(Byte status);

    /**
     * 根据创建者查询短链接
     *
     * @param createdBy 创建者标识
     * @return 短链接列表
     */
    List<Link> findByCreatedBy(String createdBy);

    /**
     * 根据长链接URL查询
     * 用于防止重复创建相同的短链接
     *
     * @param longUrl 原始长链接
     * @return Optional<Link> 短链接实体
     */
    Optional<Link> findByLongUrl(String longUrl);

    /**
     * 统计指定时间范围内创建的短链接数量
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 短链接数量
     */
    long countByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询访问量最高的前N个短链接
     * MongoDB 使用方法名查询不支持 LIMIT，需要在 Service 层处理
     *
     * @param limit 返回数量
     * @return 短链接列表（按访问量降序）
     */
    List<Link> findByOrderByAccessCountDesc();

    /**
     * 根据短链接编码删除
     */
    void deleteByShortCode(String shortCode);

    Optional<Link> findByShortCodeAndStatus(String shortCode, Integer status);

    List<Link> findByCreatedByAndStatus(String createdBy, Integer status);

    /**
     * 根据创建者、状态和标签查询短链接（用于按 tag 筛选）
     */
    List<Link> findByCreatedByAndStatusAndTagsContaining(String createdBy, Integer status, String tag);

    /**
     * 查询有短链接但没有卡片的记录
     * MongoDB 查询：查找 created_by = username 且 status = 1 的 Link
     * 在 Service 层通过程序逻辑过滤掉已有卡片的短链接
     */
    @Query("{ 'createdBy': ?0, 'status': 1 }")
    List<Link> findActiveLinksCreatedBy(String username);
}
