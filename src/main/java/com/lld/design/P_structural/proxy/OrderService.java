package com.lld.design.P_structural.proxy;

import com.lld.design.problems.HMS.Order;

interface OrderService {
    Order getOrder(String id);
}