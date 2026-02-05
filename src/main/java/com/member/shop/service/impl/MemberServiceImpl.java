package com.member.shop.service.impl;

import java.math.BigDecimal;
import com.member.shop.dao.MemberDao;
import com.member.shop.dao.impl.MemberDaoImpl;
import com.member.shop.model.Member;
import com.member.shop.service.MemberService;

public class MemberServiceImpl implements MemberService {
    
    private MemberDao memberDao = new MemberDaoImpl();

    @Override
    public Member login(String username, String password) {
        return memberDao.login(username, password);
    }
    
    @Override
    public boolean register(Member member) {
        // 檢查帳號是否重複
        Member existing = memberDao.findByUsername(member.getUsername());
        if (existing != null) {
            System.out.println("註冊失敗：帳號 [" + member.getUsername() + "] 已存在");
            return false; 
        }
        
        return memberDao.register(member);
    }

    /**
     * 修正：配合 DAO 的「減法邏輯」進行儲值
     * @param memberId 會員 ID
     * @param amount 儲值金額 (正數)
     */
    @Override
    public boolean deposit(Integer memberId, double amount) {
        if (amount <= 0) return false;
        
        // 1. 將 double 轉為 BigDecimal 確保精度
        BigDecimal depositAmount = BigDecimal.valueOf(amount);

        // 2. 【關鍵修正】利用「負負得正」原理
        // 因為 DAO 的 SQL 是: balance = balance - ?
        // 傳入「負的儲值金額」，資料庫會執行: balance - (-amount) = balance + amount
        // 這樣可以確保「增加金額」的操作也是原子性的，不需要先讀取再寫回
        return memberDao.updateBalance(memberId, depositAmount.negate());
    }
}