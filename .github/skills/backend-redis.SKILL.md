名称: backend-redis

描述:
  在为后端编写或修改代码时，始终考虑使用 Redis 作为缓冲/缓存机制——如果使用 Redis 可以带来性能、可伸缩性或一致性优势，则必须使用 Redis；否则说明原因并提供内存回退实现。

触发条件:
  - 所有后端变更（包括 Controller/Service/Repository 层）在提交前应检查本文件指导。

行为规范（Agent / 开发者指南）:
  1. 探测项目是否已包含 Redis 相关依赖（例如 `spring-boot-starter-data-redis`、`lettuce-core`、`jedis`）。
     - 如果存在：优先使用现有 Redis 客户端与连接池。
     - 如果不存在：评估是否引入 Redis（若引入成本可接受则添加依赖并实现；否则提供明确的内存缓存回退并在 PR 描述中说明理由）。
  2. 优先使用 Spring Cache 抽象或 `RedisTemplate` 来实现缓存/缓冲：
     - 对于请求级或数据缓存，使用 `@Cacheable` / `@CachePut` / `@CacheEvict`（配置 `RedisCacheManager`）。
     - 对于消息缓冲或队列，使用 Redis 列表/流（`LPUSH`/`RPOP` 或 Redis Streams）。
  3. 必须为缓存项设置合理的 TTL 并记录失效策略；对可能导致不一致的写操作使用合适的同步/删除策略。
  4. 在性能敏感路径（例如高并发读写）优先考虑 Redis，以降低数据库压力并减少响应延迟。
  5. 提交 PR 时在描述中注明是否使用了 Redis，以及为什么选择/不选择 Redis。

快速检查清单（PR reviewer 用）:
  - 是否检测到 Redis 依赖？
  - 若使用 Redis，是否有连接/序列化配置和缓存过期策略？
  - 是否考虑了回退（无 Redis 时）？
  - 是否在文档或 PR 描述中解释了选择理由与容量/TTL 设置？

示例配置（Spring Boot, application.yml）:

```yaml
spring:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    timeout: 60000ms
  cache:
    type: redis
```

示例 Java 配置（RedisCacheManager 与序列化）:

```java
@Configuration
@EnableCaching
public class RedisConfig {
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory();
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory cf) {
        RedisTemplate<String, Object> t = new RedisTemplate<>();
        t.setConnectionFactory(cf);
        t.setKeySerializer(new StringRedisSerializer());
        t.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return t;
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory cf) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));
        return RedisCacheManager.builder(cf).cacheDefaults(config).build();
    }
}
```

最佳实践提示:
  - 对于短期频繁访问的数据（例如会话、热点配置、限速计数），优先 Redis 并设置短 TTL。
  - 对于需要持久化的缓冲（如任务队列），评估 Redis 持久化（RDB/AOF）或使用持久队列系统。
  - 记录监控点：命中率、内存使用、慢操作和连接数。

失败回退建议:
  - 如果确实无法使用 Redis，应实现线程安全的本地缓存（如 Caffeine）并在代码注释与 PR 描述中声明局限性。

用途:
  - 供代码生成/修改类 Agents 使用，也可作为项目内开发者约定文档。
