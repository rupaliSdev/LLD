package com.lld.design.problems.foodDelivery.model;

import java.util.List;

public class Cart  extends BaseModel{

    Restaurant restaurant;
    User user;
    List<FoodItems> foodItemsList;
    double totalprice;
}
