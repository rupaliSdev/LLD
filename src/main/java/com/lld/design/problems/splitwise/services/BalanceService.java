package com.lld.design.problems.splitwise.services;


import com.lld.design.problems.splitwise.models.*;

import java.util.*;

public class BalanceService {

    public Map<User, Double> calculateNetBalances(List<Expense> expenses) {

        Map<User, Double> balanceMap = new HashMap<>();

        for (Expense expense : expenses) {

            for (Map.Entry<User, Double> entry :
                    expense.getPaidAmounts().entrySet()) {

                balanceMap.put(entry.getKey(),
                        balanceMap.getOrDefault(entry.getKey(), 0.0)
                                + entry.getValue());
            }

            for (Map.Entry<User, Double> entry :
                    expense.getExpenseSplit().entrySet()) {

                balanceMap.put(entry.getKey(),
                        balanceMap.getOrDefault(entry.getKey(), 0.0)
                                - entry.getValue());
            }
        }

        return balanceMap;
    }
}