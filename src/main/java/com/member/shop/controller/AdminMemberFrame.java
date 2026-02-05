package com.member.shop.controller;

import com.member.shop.dao.MemberDao;
import com.member.shop.dao.impl.MemberDaoImpl;
import com.member.shop.model.Member;
import com.member.shop.model.MemberLevel;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class AdminMemberFrame extends JFrame {
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private MemberDao memberDao = new MemberDaoImpl();
    private MainFrame mainFrame;
    private DecimalFormat df = new DecimalFormat("#,##0.00");

    public AdminMemberFrame(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setTitle("管理後台 - 會員管理系統");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- 1. 頂部標題 ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(44, 62, 80));
        JLabel titleLabel = new JLabel("會員清單管理");
        titleLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // --- 2. 中間表格 ---
        String[] columns = {"ID", "帳號", "會員等級", "當前餘額", "註冊時間"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        memberTable = new JTable(tableModel);
        memberTable.setRowHeight(30);
        
        // 設定金額欄位靠右對齊
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        memberTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        refreshTable();
        add(new JScrollPane(memberTable), BorderLayout.CENTER);

        // --- 3. 底部按鈕列 ---
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton updateLevelBtn = new JButton("調整會員等級");
        JButton deleteBtn = new JButton("移除會員帳號");
        JButton backBtn = new JButton("返回首頁");

        // 樣式設定
        updateLevelBtn.setBackground(new Color(52, 152, 219));
        updateLevelBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);

        bottomBar.add(updateLevelBtn);
        bottomBar.add(deleteBtn);
        bottomBar.add(backBtn);
        add(bottomBar, BorderLayout.SOUTH);

        // --- 4. 事件處理 ---
        
        // 修改等級
        updateLevelBtn.addActionListener(e -> handleUpdateLevel());

        // 刪除會員
        deleteBtn.addActionListener(e -> handleDeleteMember());

        // 返回 (隱藏自己，顯示主視窗)
        backBtn.addActionListener(e -> {
            this.dispose();
            mainFrame.setVisible(true);
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Member> members = memberDao.findAll();
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                m.getId(),
                m.getUsername(),
                m.getLevel(),
                "$" + df.format(m.getBalance()),
                m.getCreatedAt()
            });
        }
    }

    private void handleUpdateLevel() {
        int row = memberTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "請先從表格中選擇一位會員");
            return;
        }

        Integer memberId = (Integer) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        MemberLevel currentLevel = (MemberLevel) tableModel.getValueAt(row, 2);

        MemberLevel[] levels = MemberLevel.values();
        MemberLevel selected = (MemberLevel) JOptionPane.showInputDialog(
                this, 
                "修改會員 [" + username + "] 的等級：", 
                "等級調整",
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                levels, 
                currentLevel);

        if (selected != null && selected != currentLevel) {
            if (memberDao.updateLevel(memberId, selected)) {
                JOptionPane.showMessageDialog(this, "等級已更新為: " + selected);
                refreshTable();
            }
        }
    }

    private void handleDeleteMember() {
        int row = memberTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "請選擇要刪除的會員");
            return;
        }

        Integer memberId = (Integer) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);

        // 防止管理員不小心刪除自己 (假設管理員帳號是固定的或是從 mainFrame 取得)
        if (username.equals(mainFrame.getCurrentMember().getUsername())) {
            JOptionPane.showMessageDialog(this, "不能刪除當前登入的管理員帳號！", "警告", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "確定要永久刪除會員 [" + username + "] 嗎？\n此動作無法還原！", 
                "危險操作確認", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (memberDao.delete(memberId)) {
                JOptionPane.showMessageDialog(this, "會員已成功移除");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "刪除失敗，該會員可能已有訂單紀錄。");
            }
        }
    }
}