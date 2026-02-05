package com.member.shop.dao;

import com.member.shop.model.Order;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface OrderDao {

    Integer createOrder(Integer memberId, BigDecimal totalPrice);
    
    void insertItem(int orderId, int productId, int quantity, BigDecimal price);
    
    List<Order> findAll();
    List<Order> findByMemberId(Integer memberId);
    List<Map<String, Object>> findOrderDetails(Integer orderId);
    
    void delete(Integer id);
}