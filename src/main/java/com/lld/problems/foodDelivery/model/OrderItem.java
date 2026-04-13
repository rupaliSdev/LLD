package com.lld.problems.foodDelivery.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor
public class OrderItem  extends BaseModel{
    FoodItems foodItem;
    int count;
}
