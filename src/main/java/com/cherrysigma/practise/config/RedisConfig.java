package src.main.java.com.cherrysigma.practise.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置
 *
 * 作用：
 * 1. 使用 Spring Boot 自动配置的 Redis 连接（从 application.properties 读取）
 * 2. 配置 RedisTemplate 支持 LocalDateTime 等 Java 时间类型
 * 3. 使用 JSON 序列化，便于调试和跨语言使用
 *
 * 注意：
 * - 删除了手写的 redisConnectionFactory()，让 Spring Boot 自动从配置文件读取
 * - 所有 Service 将使用统一的 Redis 连接配置（spring.redis.host / spring.redis.port）
 */
@Configuration
public class RedisConfig {

    /**
     * 缓存键前缀常量
     */
    public static class CacheConstants {
        public static final String LINK_PREFIX = "link:";
        public static final String COUNT_PREFIX = "count:";
    }

    /**
     * 自定义 RedisTemplate 配置
     *
     * @param redisConnectionFactory Spring Boot 自动配置的连接工厂
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);

        // 创建 ObjectMapper 并注册 Java 时间模块
        ObjectMapper objectMapper = new ObjectMapper();

        // 注册 JavaTimeModule 以支持 LocalDateTime、LocalDate 等
        objectMapper.registerModule(new JavaTimeModule());

        // 禁用将日期写为时间戳
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 设置可见性
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 忽略未知字段，避免旧缓存中存在额外字段导致反序列化失败
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // 启用默认类型，用于反序列化时确定类型（保留原有逻辑）
        objectMapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.NON_FINAL
        );

        // 创建 JSON 序列化器并注入定制的 ObjectMapper
        // 使用新的构造函数方式，避免 deprecated 警告
        Jackson2JsonRedisSerializer<Object> jsonSerializer =
            new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);

        // String 序列化器
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // key 采用 String 的序列化方式
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // value 序列化方式采用 jackson
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }
}
