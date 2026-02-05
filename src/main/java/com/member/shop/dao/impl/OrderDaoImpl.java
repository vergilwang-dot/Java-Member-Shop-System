package com.member.shop.dao.impl;

import com.member.shop.dao.OrderDao;
import com.member.shop.model.Order;
import com.member.shop.util.DbUtils;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDaoImpl implements OrderDao {

    @Override
    public Integer createOrder(Integer memberId, BigDecimal totalPrice) {
        String sql = "INSERT INTO orders (member_id, total_price, created_at) VALUES (?, ?, NOW())";
        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, memberId);
            pstmt.setBigDecimal(2, totalPrice);
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void insertItem(int orderId, int productId, int quantity, BigDecimal price) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, price_at_time) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantity);
            pstmt.setBigDecimal(4, price);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Order> findByMemberId(Integer memberId) {
        String sql = "SELECT * FROM orders WHERE member_id = ? ORDER BY created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    @Override
    public List<Map<String, Object>> findOrderDetails(Integer orderId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM view_order_details WHERE order_id = ?";
                     
        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, orderId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", rs.getString("product_name")); 
                    map.put("price", rs.getBigDecimal("price_at_time")); 
                    map.put("quantity", rs.getInt("quantity"));
                    map.put("subtotal", rs.getBigDecimal("subtotal")); 
                    list.add(map);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    @Override
    public void delete(Integer orderId) {
        String sqlItems = "DELETE FROM order_items WHERE order_id = ?";
        String sqlOrder = "DELETE FROM orders WHERE id = ?";
        
        try (Connection conn = DbUtils.getConnection()) {
            conn.setAutoCommit(false); // 開啟交易
            try {
                // 1. 先刪除子表 (明細)
                try (PreparedStatement ps1 = conn.prepareStatement(sqlItems)) {
                    ps1.setInt(1, orderId);
                    ps1.executeUpdate();
                }
                // 2. 再刪除主表 (訂單)
                try (PreparedStatement ps2 = conn.prepareStatement(sqlOrder)) {
                    ps2.setInt(1, orderId);
                    ps2.executeUpdate();
                }
                conn.commit(); // 提交成功
            } catch (SQLException ex) {
                conn.rollback(); // 發生錯誤回滾
                ex.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 將資料庫結果映射至 Order 物件
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setMemberId(rs.getInt("member_id")); 
        o.setTotalPrice(rs.getBigDecimal("total_price"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        return o;
    }
}