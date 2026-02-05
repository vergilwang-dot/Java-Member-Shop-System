package com.member.shop.dao;

import com.member.shop.model.Product;
import java.util.List;

public interface ProductDao {
	// 前台與後台通用
    List<Product> findAll();
    Product findById(Integer id);

    // 後台管理 CRUD
    void add(Product product);
    void update(Product product);
    void delete(Integer id);
    
    // 交易處理：結帳扣庫存
    void updateStock(Integer id, Integer amount);
}
