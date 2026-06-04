package common_tools_utils;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ratelimit")
public class RateLimitProperties {
    private boolean enabled = true;
    private String prefix = "limit";
    private int defaultCapacity = 100;
    private int defaultRate = 10;
    private String fallback = "pass";
}
