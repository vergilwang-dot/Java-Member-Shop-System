package com.member.shop.service;

import com.member.shop.model.Member;

public interface MemberService {
    // 登入邏輯：驗證成功回傳 Member 物件，失敗回傳 null
    Member login(String username, String password);
    
    // 註冊邏輯：包含檢查帳號是否已存在
    boolean register(Member member);
    
    // 儲值邏輯：更新會員餘額
    boolean deposit(Integer memberId, double amount);

}
