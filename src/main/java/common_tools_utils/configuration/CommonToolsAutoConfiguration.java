package common_tools_utils.configuration;

import common_tools_utils.ExcelUtil;
import common_tools_utils.Exception.GlobalExceptionHandle;
import common_tools_utils.Jackson_util;
import common_tools_utils.RateLimit.RateLimitClient;
import common_tools_utils.RateLimit.RateLimitFactory;import common_tools_utils.RateLimit.RateLimitFactory;
import common_tools_utils.RateLimitProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
@EnableConfigurationProperties(RateLimitProperties.class)
@Configuration
public class CommonToolsAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandle globalExceptionHandler() {
        return new GlobalExceptionHandle();
    }

    // 限流器客户端
    @Bean
    @ConditionalOnMissingBean
    public RateLimitClient rateLimiterClient(RateLimitFactory rateLimitFactory) {
        return new RateLimitClient(rateLimitFactory);
    }

    // 限流策略工厂
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Bean
    @ConditionalOnClass(StringRedisTemplate.class)
    @ConditionalOnMissingBean
    public RateLimitFactory rateLimitFactory(StringRedisTemplate redisTemplate) {
        return new RateLimitFactory(redisTemplate);
    }
}
