package com.member.shop.controller;

import com.formdev.flatlaf.FlatLightLaf;
import com.member.shop.model.Member;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private Member currentMember; 

    public static final String LOGIN_PAGE = "LOGIN";
    public static final String SHOP_PAGE = "SHOP";
    
    // 關鍵：將 Panel 提升為成員變數
    private LoginPanel loginPanel;
    private ShopPanel shopPanel;

    public MainFrame() {
        setTitle("至尊會員購物系統 v1.0");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. 初始化頁面
        loginPanel = new LoginPanel(this);
        shopPanel = new ShopPanel(this);

        // 2. 加入主容器
        mainPanel.add(loginPanel, LOGIN_PAGE);
        mainPanel.add(shopPanel, SHOP_PAGE);
        add(mainPanel);

        // 3. 預設顯示登入頁
        cardLayout.show(mainPanel, LOGIN_PAGE);
    }

    // 登入成功後執行的邏輯
    public void loginSuccess(Member member) {
        this.currentMember = member; 
        
        // 呼叫 ShopPanel 的 public 方法刷新資料
        if (shopPanel != null) {
            shopPanel.initData(member); 
        }
        
        cardLayout.show(mainPanel, SHOP_PAGE); 
    }

    public void logout() {
        this.currentMember = null;
        cardLayout.show(mainPanel, LOGIN_PAGE);
    }
    
    public Member getCurrentMember() {
        return currentMember;
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}