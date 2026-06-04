package common_tools_utils.RateLimit;

import org.springframework.beans.propertyeditors.CurrencyEditor;

import java.security.DrbgParameters;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class LocalLeapBucketStrategy implements RateLimitStrategy {
    private Long capacity=1L;
    private final Map<String,LeapBucketPojo>cache=new ConcurrentHashMap<>();
    @Override
    //整体的执行流程还是没变化，但是修改成了map之后，还是选择了直接加锁确保安全。
    public boolean tryAcquire(String key, int maxCount, long period) {
        LeapBucketPojo obj=cache.computeIfAbsent(key,k->new LeapBucketPojo());
        synchronized (obj) {
            long now = System.currentTimeMillis();
            Long tmp_last_time = obj.getLast_time();
            long last_time = tmp_last_time == null ? now : tmp_last_time;
            Long tmp_currentW = obj.getCurrent_water();
            long currentW = tmp_currentW == null ? 0 : tmp_currentW;
            long timestamp = now - last_time;
            long leakWater = timestamp * maxCount/period;
            currentW = Math.max(0, currentW - leakWater);
            if (currentW < capacity) {
                //可以通过
                obj.setCurrent_water(currentW + 1);
                obj.setLast_time(now);
                return true;
            }
            return false;
        }
    }
}
