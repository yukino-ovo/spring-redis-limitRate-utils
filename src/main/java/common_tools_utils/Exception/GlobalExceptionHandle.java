package common_tools_utils.Exception;

import common_tools_utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandle {
    //TODO:写法很简单，就是单纯的匹配各个异常，处理一下即可.

    // 业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.error("业务异常：{}", e.getMessage());
        return Result.of(e.getCode(), e.getMessage());
    }

    // 限流异常
    @ExceptionHandler(RateLimitException.class)
    public Result<?> handleRateLimitException(RateLimitException e) {
        log.warn("限流触发：{}", e.getMessage());
        return Result.rateLimit();
    }

    // 参数异常
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgException(IllegalArgumentException e) {
        log.error("参数异常：{}", e.getMessage());
        return Result.fail(e.getMessage());
    }

    // 系统未知异常
    @ExceptionHandler(Throwable.class)
    public Result<?> handleThrowable(Throwable t) {
        log.error("系统异常", t);
        return Result.fail("服务器繁忙，请稍后再试");
    }
}
