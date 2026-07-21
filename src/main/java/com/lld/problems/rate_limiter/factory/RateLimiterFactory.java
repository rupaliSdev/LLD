package com.lld.problems.rate_limiter.factory;

import com.lld.problems.rate_limiter.limiter.SlidingWindowLogRateLimiter;
import com.lld.problems.rate_limiter.limiter.TokenBucketRateLimiter;
import com.lld.problems.rate_limiter.enums.RateLimitType;
import com.lld.problems.rate_limiter.limiter.*;
import com.lld.problems.rate_limiter.model.RateLimitConfig;

import static com.lld.problems.rate_limiter.enums.RateLimitType.*;

public class RateLimiterFactory {
    public static RateLimiter createRateLimiter(RateLimitType algo, RateLimitConfig config) {
        return switch (algo) {
            case TOKEN_BUCKET -> new TokenBucketRateLimiter(config);
            case FIXED_WINDOW -> new FixedWindowRateLimiter(config);
            case SLIDING_WINDOW_LOG -> new SlidingWindowLogRateLimiter(config);
            default -> throw new IllegalArgumentException("Unknown algorithm: " + algo);
        };
    }
}