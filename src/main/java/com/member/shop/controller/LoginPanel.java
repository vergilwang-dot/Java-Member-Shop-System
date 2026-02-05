package com.member.shop.controller;

import com.member.shop.model.Member;
import com.member.shop.model.MemberLevel;
import com.member.shop.service.MemberService;
import com.member.shop.service.impl.MemberServiceImpl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class LoginPanel extends JPanel {
    private MainFrame frame;
    private JTextField userField;
    private JPasswordField passField;
    private MemberService memberService = new MemberServiceImpl();

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        
        setBackground(Color.WHITE);
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- 1. 標題 ---
        JLabel titleLabel = new JLabel("系統登入", JLabel.CENTER);
        titleLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // --- 2. 帳號 ---
        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        add(new JLabel("帳號:"), gbc);
        
        userField = new JTextField(20);
        userField.setPreferredSize(new Dimension(0, 30));
        gbc.gridx = 1;
        add(userField, gbc);

        // --- 3. 密碼 ---
        gbc.gridy = 2; gbc.gridx = 0;
        add(new JLabel("密碼:"), gbc);
        
        passField = new JPasswordField(20);
        passField.setPreferredSize(new Dimension(0, 30));
        gbc.gridx = 1;
        add(passField, gbc);

        // --- 4. 按鈕列 (使用 JPanel 包裹兩個按鈕) ---
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setOpaque(false);

        // 登入按鈕
        JButton loginBtn = new JButton("立即登入");
        loginBtn.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
        loginBtn.setBackground(new Color(52, 152, 219)); 
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 註冊按鈕
        JButton registerBtn = new JButton("註冊帳號");
        registerBtn.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
        registerBtn.setBackground(new Color(149, 165, 166)); // 灰色調
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        add(btnPanel, gbc);

        // --- 5. 事件監聽 ---
        loginBtn.addActionListener(e -> performLogin());
        registerBtn.addActionListener(e -> handleRegister());
        passField.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "請輸入帳號與密碼", "提醒", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Member member = memberService.login(username, password);
        if (member != null) {
            JOptionPane.showMessageDialog(this, "登入成功，歡迎回來 " + member.getUsername() + "！");
            frame.loginSuccess(member);
            userField.setText("");
            passField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "帳號或密碼錯誤", "登入失敗", JOptionPane.ERROR_MESSAGE);
            passField.setText("");
        }
    }

    /**
     * 處理註冊邏輯
     */
    private void handleRegister() {
        JTextField regUser = new JTextField();
        JPasswordField regPass = new JPasswordField();
        Object[] message = {
            "設定新帳號:", regUser,
            "設定新密碼:", regPass
        };

        int option = JOptionPane.showConfirmDialog(this, message, "會員註冊", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = regUser.getText().trim();
            String password = new String(regPass.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "內容不可為空！");
                return;
            }

            // 封裝新會員資訊
            Member newMember = new Member();
            newMember.setUsername(username);
            newMember.setPassword(password);
            newMember.setLevel(MemberLevel.BRONZE); // 依照需求：預設等級
            newMember.setBalance(new BigDecimal("1000.00")); // 給予初始金額

            // 呼叫 Service 進行註冊
            if (memberService.register(newMember)) {
                JOptionPane.showMessageDialog(this, "註冊成功！預設等級：BRONZE\n贈送初始金額：$1,000.00");
            } else {
                JOptionPane.showMessageDialog(this, "註冊失敗：帳號可能重複或系統錯誤", "錯誤", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}