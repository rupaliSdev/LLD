package com.lld.design.problems.foodDelivery.model;



import java.util.List;

public class Order {
    int id;
    User user;
    List<OrderItem> orderItems;
    double amount;
    OrderType type;
    OrderStatus status;
    Restaurant restaurant;
    Transaction transaction;

}
