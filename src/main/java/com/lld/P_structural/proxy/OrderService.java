package com.lld.P_structural.proxy;

import com.lld.problems.HMS.Order;

interface OrderService {
    Order getOrder(String id);
}