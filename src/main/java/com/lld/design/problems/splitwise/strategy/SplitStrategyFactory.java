package com.lld.design.problems.splitwise.strategy;


import com.lld.design.problems.splitwise.models.SplitType;

import static com.lld.design.problems.splitwise.models.SplitType.*;

public class SplitStrategyFactory {
    public static SplitStrategy getStrategy(SplitType type) {

        return switch (type) {
            case EQUAL -> new EqualSplitStrategy();
            case EXACT -> new ExactSplitStrategy();
            case PERCENTAGE -> new PercentageSplitStrategy();
            default -> throw new RuntimeException("Invalid Split Type");
        };

    }
}
