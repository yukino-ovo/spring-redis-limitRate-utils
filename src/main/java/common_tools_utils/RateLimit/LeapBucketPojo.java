package common_tools_utils.RateLimit;

import lombok.Data;

@Data
public class LeapBucketPojo {
    Long last_time;
    Long current_water;
}
