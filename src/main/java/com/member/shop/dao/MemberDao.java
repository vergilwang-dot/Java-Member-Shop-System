package com.member.shop.dao;

import com.member.shop.model.Member;
import com.member.shop.model.MemberLevel; // 引入等級列舉
import java.math.BigDecimal;
import java.util.List;

public interface MemberDao {
    // --- 基礎會員功能 ---
    
    // 註冊新會員
    boolean register(Member member);
    
    // 登入驗證
    Member login(String username, String password);
    
    // 根據 ID 查詢會員
    Member findById(Integer id);
    
    // 根據帳號查詢 (註冊時檢查重複使用)
    Member findByUsername(String username);
    
    // 更新會員餘額 (儲值或扣款使用)
    boolean updateBalance(Integer id, BigDecimal amount);

    // --- 管理員專屬功能  ---

    // 取得所有會員清單 (用於管理員表格顯示)
    List<Member> findAll();

    // 刪除會員
    boolean delete(Integer id);

    // 修改會員等級 (管理員手動調整，如 BRONZE 升級到 GOLD)
    boolean updateLevel(Integer id, MemberLevel level);
}