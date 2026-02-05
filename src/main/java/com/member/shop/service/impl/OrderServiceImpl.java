package com.member.shop.service.impl;

import com.member.shop.dao.*;
import com.member.shop.dao.impl.*;
import com.member.shop.model.*;
import com.member.shop.service.OrderService;
import com.member.shop.util.DbUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class OrderServiceImpl implements OrderService {
    private OrderDao orderDao = new OrderDaoImpl();
    private ProductDao productDao = new ProductDaoImpl();
    private MemberDao memberDao = new MemberDaoImpl();

    @Override
    public Order checkout(Member member, Map<Integer, Integer> cart) {
        // 1. 計算總額 (修正 BigDecimal 精度誤差)
        BigDecimal total = calculateTotal(cart, member.getLevel().getDiscount());
        
        // 2. 結帳前預檢：檢查當前 Java 物件中的餘額是否足夠
        if (member.getBalance().compareTo(total) < 0) {
            throw new RuntimeException("結帳失敗：餘額不足！ (還差 $" + total.subtract(member.getBalance()) + ")");
        }

        Connection conn = null;
        Integer orderId = null;

        try {
            conn = DbUtils.getConnection();
            conn.setAutoCommit(false); // 開啟資料庫交易 (Transaction)

            // 3. 建立訂單主檔
            orderId = orderDao.createOrder(member.getId(), total);
            if (orderId == null) throw new SQLException("建立訂單失敗");

            // 4. 處理購物車明細與更新商品庫存
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Product p = productDao.findById(entry.getKey());
                if (p == null) throw new RuntimeException("商品不存在");
                if (p.getStock() < entry.getValue()) {
                    throw new RuntimeException("商品 [" + p.getName() + "] 庫存不足！");
                }

                // 記錄購買當下的單價
                orderDao.insertItem(orderId, p.getId(), entry.getValue(), p.getPrice());
                // 減少庫存
                productDao.updateStock(p.getId(), -entry.getValue());
            }

            // 5. 【關鍵修正】資料庫扣款
            // 配合 DAO 的修正，這裡傳入正值 total，SQL 會執行 balance = balance - total
            if (!memberDao.updateBalance(member.getId(), total)) {
                throw new SQLException("餘額扣款失敗");
            }

            // 6. 【關鍵修正】同步 Java 端的 Member 物件餘額
            // 直接從資料庫抓取扣款後的最準確數值，避免與資料庫脫節
            Member latestMember = memberDao.findById(member.getId());
            if (latestMember != null) {
                member.setBalance(latestMember.getBalance());
            }

            conn.commit(); // 提交交易
            
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            throw new RuntimeException(e.getMessage());
        } finally {
            if (conn != null) {
                try { 
                    conn.setAutoCommit(true); 
                    conn.close(); 
                } catch (SQLException e) { 
                    e.printStackTrace(); 
                }
            }
        }

        Order order = new Order();
        order.setId(orderId);
        order.setTotalPrice(total);
        return order;
    }

    /**
     * 計算總金額並處理折扣與精度問題
     */
    private BigDecimal calculateTotal(Map<Integer, Integer> cart, double discountRate) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product p = productDao.findById(entry.getKey());
            if (p != null) {
                BigDecimal itemPrice = p.getPrice().multiply(new BigDecimal(entry.getValue()));
                total = total.add(itemPrice);
            }
        }
        // 使用 BigDecimal.valueOf 並設定兩位小數 (RoundingMode.HALF_UP)
        // 徹底解決 2007.0000000000069 這種長小數點問題
        return total.multiply(BigDecimal.valueOf(discountRate))
                    .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public List<Order> getHistory(Integer memberId) {
        return orderDao.findByMemberId(memberId);
    }

    @Override
    public List<Order> findAll() {
        return orderDao.findAll();
    }

    @Override
    public void delete(Integer id) {
        orderDao.delete(id);
    }
}