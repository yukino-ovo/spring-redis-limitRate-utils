package common_tools_utils.RateLimit;

public enum RateLimitEnum {
    LOCAL_LEAP_BUCKET,
    LOCAL_SLIDING_WINDOW,
    LOCAL_TOKEN_BUCKET,

    REDIS_LEAP_BUCKET,
    REDIS_SLIDING_WINDOW,
    REDIS_TOKEN_BUCKET
}
