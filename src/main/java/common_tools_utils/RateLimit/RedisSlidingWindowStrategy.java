package common_tools_utils.RateLimit;

import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisSlidingWindowStrategy implements RateLimitStrategy {
    public RedisSlidingWindowStrategy(StringRedisTemplate redisTemplate) {

    }

    @Override
    public boolean tryAcquire(String key, int maxCount, long period) {
        return false;
    }
}
