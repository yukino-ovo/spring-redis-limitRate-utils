package common_tools_utils.RateLimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
//实现的策略工厂
public class RateLimitFactory {
    //导入参数
    //根据传入的枚举类型，返回一个真正的策略实现，客户端那边就可以直接拿到对应的实现了。

    //本地的限流器，做到全项目唯一，只靠key进行区分参数。
    private final StringRedisTemplate redisTemplate;
    private final LocalSlidingWindowStrategy localSlidingWindow = new LocalSlidingWindowStrategy();
    private final LocalLeapBucketStrategy localLeapBucket = new LocalLeapBucketStrategy();
    private final LocalTokenBucketStrategy localTokenBucket = new LocalTokenBucketStrategy();
    public RateLimitFactory(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    public RateLimitStrategy getStrategy(RateLimitEnum type) {
        return switch (type) {
            case LOCAL_LEAP_BUCKET -> localLeapBucket;
            case LOCAL_SLIDING_WINDOW -> localSlidingWindow;
            case LOCAL_TOKEN_BUCKET -> localTokenBucket;

            case REDIS_LEAP_BUCKET -> new RedisFixedWindowStrategy(redisTemplate);
            case REDIS_SLIDING_WINDOW -> new RedisSlidingWindowStrategy(redisTemplate);
            case REDIS_TOKEN_BUCKET -> new RedisTokenBucketStrategy(redisTemplate);
        };
    }
}
