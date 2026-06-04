package common_tools_utils.RateLimit;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Component;

import java.util.List;
//okl了
@Component
public class RedisTokenBucketStrategy implements RateLimitStrategy {
    private StringRedisTemplate stringRedisTemplate;
    private DefaultRedisScript<Long>redisScript;
    public RedisTokenBucketStrategy(StringRedisTemplate stringRedisTemplate){
        this.stringRedisTemplate=stringRedisTemplate;
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("xxxx")));
        redisScript.setResultType(Long.class);
    }
    @Override
    public boolean tryAcquire(String key, int maxCount, long period) {
        //令牌桶算法，开始书写
        String redisKey=key+"xx";
        long now= System.currentTimeMillis();
        long capacity=110000L;
        Long result=stringRedisTemplate.execute(
                redisScript,
                List.of(redisKey),
                now,
                capacity,
                maxCount,
                1L
        );
        return result!=null && result==1;
    }
}
