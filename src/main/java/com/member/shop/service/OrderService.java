package com.member.shop.service;

import com.member.shop.model.Member;
import com.member.shop.model.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {

    Order checkout(Member member, Map<Integer, Integer> cart);

    List<Order> getHistory(Integer memberId);
    List<Order> findAll();

    void delete(Integer id);
}