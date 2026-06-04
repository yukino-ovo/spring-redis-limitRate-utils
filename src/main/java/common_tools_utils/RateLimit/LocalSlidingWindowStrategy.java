package common_tools_utils.RateLimit;

import java.util.Deque;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

public class LocalSlidingWindowStrategy implements RateLimitStrategy {
    //本地唯一的map，储存各个元数据
    //我们改为使用双端队列+syn，省的copyList的不正确和资源消耗等等问题。
    private final ConcurrentHashMap<String, Deque<Long>> windowCache = new ConcurrentHashMap<>();
    @Override
    public boolean tryAcquire(String key, int maxCount, long period) {
        //开始书写滑动窗口限流的本地版本。
        long now=System.currentTimeMillis();
        //cia相较于getOrDefault的区别，一个只返回不插入，一个返回并且插入
        Deque<Long>timestamps=windowCache.computeIfAbsent(key,k->new LinkedList<>());
        //通过当前的时间，计算出上一次时间的窗口起始
        long windowStart=now-period*1000;
        //加锁，如果队列里存在不是这一区间的，直接去掉，因为没意义。所有在这个时间窗口内的数据要作为size累加的基础。
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
                timestamps.removeFirst();
            }
            if (timestamps.size() < maxCount) {
                timestamps.addLast(now);
                return true;
            }
            return false;
        }
    }
}
