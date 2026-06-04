package common_tools_utils.RateLimit;

import org.apache.commons.collections4.keyvalue.TiedMapEntry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class LocalTokenBucketStrategy implements RateLimitStrategy {

    //需要一个实体类作为储存。
    //1.桶的容量直接写死，或者填充
    private static final Long capacity=1000L;
    private static final Long request=1L;
    private final Map<String,tokenBucketPojo>cache=new ConcurrentHashMap<>();
    @Override
    public boolean tryAcquire(String key, int maxCount, long period) {
        //实现一个本地版本的令牌桶限流器。
        //假定请求的就是1个令牌。
        //拿到当前的时间戳
        tokenBucketPojo obj=cache.computeIfAbsent(key,k->new tokenBucketPojo());
        synchronized (obj) {
            long now = System.currentTimeMillis();
            Long tmpTokens = obj.getTokens();
            long tokens = tmpTokens == null ? capacity : tmpTokens;
            Long tmp_last_time = obj.getLast_time();
            long last_time = tmp_last_time == null ? now : tmp_last_time;
            //计算差距
            long timestamp = now - last_time;//时间差，这段时间内应该生成一定的令牌，假设1秒10个
            long newTokens = timestamp * maxCount / period;//先乘再除，防止长除法导致丢失数据。
            if (newTokens > 0) {
                //实际补充数量大于0
                tokens=Math.min(capacity,tokens+newTokens);
            }
            boolean allow = false;
            if (tokens > request) {
                allow = true;
                tokens -= request;
                last_time = now;
                obj.setTokens(tokens);
                obj.setLast_time(last_time);
            }
            return allow;
        }
    }
}
