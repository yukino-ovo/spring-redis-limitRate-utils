package common_tools_utils.RateLimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RateLimitClient {
    //需要一个工厂
    private RateLimitFactory factory;

    public RateLimitClient(RateLimitFactory factory) {
        this.factory = factory;
    }
    //对应的方法
    //1.策略类型。 2.key 3.恢复速率。4，恢复的单位时间
    public boolean tryAcquire(RateLimitEnum type,String key,int rate,long time){
        RateLimitStrategy strategy=factory.getStrategy(type);
        return strategy.tryAcquire(key,rate,time);
    }
    //默认的策略，如果没传递type。
    public boolean tryAcquireDefault(String key, int maxCount, long period) {
        return tryAcquire(RateLimitEnum.REDIS_SLIDING_WINDOW, key, maxCount, period);
    }
}
