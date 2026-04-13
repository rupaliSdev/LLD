package com.lld.problems.splitwise.strategy;


import com.lld.problems.splitwise.models.User;

import java.util.Map;
import java.util.Set;

public class ExactSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Double> calculateSplit(double totalAmount, Set<User> users, Map<User, Double> inputData) {
        return Map.of();
    }
}
