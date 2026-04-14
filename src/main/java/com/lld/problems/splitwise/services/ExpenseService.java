package com.lld.problems.splitwise.services;


import com.lld.problems.splitwise.models.Expense;
import com.lld.problems.splitwise.models.Group;
import com.lld.problems.splitwise.models.SplitType;
import com.lld.problems.splitwise.models.User;
import com.lld.problems.splitwise.strategy.SplitStrategy;
import com.lld.problems.splitwise.strategy.SplitStrategyFactory;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

public class ExpenseService {

    public Expense createExpense(String id,
                                 String description,
                                 User createdBy,
                                 Group group,
                                 double totalAmount,
                                 Map<User, Double> paidAmounts,
                                 SplitType splitType,
                                 Set<User> splitUsers,
                                 Map<User, Double> inputData){


        SplitStrategy strategy = SplitStrategyFactory.getStrategy(splitType);
        Map<User ,Double> owedAmounts = strategy.calculateSplit(totalAmount,splitUsers,inputData);
        Expense expense= new Expense(id,
                description,totalAmount, LocalDateTime.now(),
                paidAmounts,
                owedAmounts,owedAmounts,group);
        group.addExpense(expense);
        return expense;
    }




}
