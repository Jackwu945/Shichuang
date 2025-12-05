package src.main.java.com.cherrysigma.practise.repository;

import src.main.java.com.cherrysigma.practise.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层
 * 继承 MongoRepository 提供基础 CRUD 操作
 *
 * 核心功能：
 * - 用户注册/登录查询
 * - 用户名/邮箱唯一性校验
 * - 用户状态管理
 * - 用户统计查询
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * 根据用户名查询用户
     * 用于登录验证和用户名唯一性检查
     *
     * @param username 用户名
     * @return Optional<User>
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查询用户
     * 用于邮箱唯一性检查和找回密码功能
     *
     * @param email 邮箱地址
     * @return Optional<User>
     */
    Optional<User> findByEmail(String email);

    /**
     * 检查用户名是否已存在
     * 用于注册时的快速验证
     *
     * @param username 用户名
     * @return true=已存在，false=可用
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     * 用于注册时的快速验证
     *
     * @param email 邮箱地址
     * @return true=已存在，false=可用
     */
    boolean existsByEmail(String email);

    /**
     * 根据用户名和状态查询用户
     * 用于登录时验证账户是否可用
     *
     * @param username 用户名
     * @param status 账户状态（1=正常）
     * @return Optional<User>
     */
    Optional<User> findByUsernameAndStatus(String username, Integer status);

    /**
     * 根据状态查询用户列表
     * 用于管理后台查询正常/禁用用户
     *
     * @param status 账户状态
     * @return List<User>
     */
    List<User> findByStatus(Integer status);

    /**
     * 根据角色查询用户列表
     * 用于管理后台查询管理员
     *
     * @param role 用户角色
     * @return List<User>
     */
    List<User> findByRole(String role);

    /**
     * 查询注册时间范围内的用户
     * 用于统计新增用户数
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return List<User>
     */
    List<User> findByRegisterTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询创建短链接数量大于指定值的用户
     * 用于统计活跃用户
     *
     * @param count 短链接数量阈值
     * @return List<User>
     */
    List<User> findByLinkCountGreaterThan(Long count);

    /**
     * 查询最后登录时间在指定日期之前的用户
     * 用于清理不活跃账户
     *
     * @param dateTime 时间阈值
     * @return List<User>
     */
    List<User> findByLastLoginTimeBefore(LocalDateTime dateTime);

    /**
     * 统计指定状态的用户数量
     * 用于后台数据统计
     *
     * @param status 账户状态
     * @return 用户数量
     */
    long countByStatus(Integer status);

    /**
     * 统计指定角色的用户数量
     *
     * @param role 用户角色
     * @return 用户数量
     */
    long countByRole(String role);
}