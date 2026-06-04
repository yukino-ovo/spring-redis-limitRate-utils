package common_tools_utils.RateLimit;

import lombok.Data;

@Data
public class tokenBucketPojo {
    Long last_time;
    Long tokens;

}
