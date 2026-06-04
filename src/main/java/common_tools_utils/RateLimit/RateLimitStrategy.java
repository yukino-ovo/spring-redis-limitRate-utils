package common_tools_utils.RateLimit;

 /*
  * 依靠策略模式实现的多种限流器操作。
  */
public interface RateLimitStrategy {
    /*
     * 尝试获取限流许可
     * @param key 限流key（如接口名、IP、用户ID）
     * @param maxCount 最大允许数量
     * @param period 周期，单位秒
     * @return true=允许通过 false=限流
     */
     //作为一个接口，只有这么一个，其他都去实现即可。返回值就是是否放行。
    boolean tryAcquire(String key, int maxCount, long period);
}
