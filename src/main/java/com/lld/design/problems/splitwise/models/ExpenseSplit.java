package com.lld.design.problems.splitwise.models;

public class ExpenseSplit {

    Expense expense;
    User userToBeSplitted;

    SplitType splitType;
    public ExpenseSplit(Expense expense, User userToBeSplitted) {
        this.expense = expense;
        this.userToBeSplitted = userToBeSplitted;
    }
}

