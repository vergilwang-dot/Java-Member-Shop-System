package com.member.shop.controller;

import com.member.shop.model.Order;
import com.member.shop.service.OrderService;
import com.member.shop.service.impl.OrderServiceImpl;
import com.member.shop.dao.OrderDao;
import com.member.shop.dao.impl.OrderDaoImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

public class AdminOrderFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private OrderService orderService = new OrderServiceImpl();
    private OrderDao orderDao = new OrderDaoImpl();
    private JFrame parentFrame;

    public AdminOrderFrame(JFrame parent) {
        this.parentFrame = parent;
        setTitle("至尊購物系統 - 全域訂單管理");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(150, 150, 700, 500);
        setLayout(new BorderLayout(10, 10));

        // 1. 表格設定
        String[] columns = {"訂單 ID", "會員 ID", "總金額", "成立時間"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        
        // 雙擊查看明細 (複用之前的功能)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    showOrderDetail();
                }
            }
        });
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 2. 按鈕區
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("重新整理");
        JButton deleteBtn = new JButton("刪除訂單");
        deleteBtn.setForeground(Color.RED);

        refreshBtn.addActionListener(e -> refreshTable());
        deleteBtn.addActionListener(e -> handleDelete());

        btnPanel.add(new JLabel("※ 雙擊列可查看該訂單明細內容 "));
        btnPanel.add(refreshBtn);
        btnPanel.add(deleteBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // 3. 視窗關閉監聽 (回後台主選單)
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (parentFrame != null) parentFrame.setVisible(true);
            }
        });

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<Order> orders = orderService.findAll(); // 呼叫 Service 拿全部訂單
        for (Order o : orders) {
            model.addRow(new Object[]{ o.getId(), o.getMemberId(), o.getTotalPrice(), o.getCreatedAt() });
        }
    }

    private void showOrderDetail() {
        int row = table.getSelectedRow();
        Integer orderId = (Integer) table.getValueAt(row, 0);
        List<Map<String, Object>> details = orderDao.findOrderDetails(orderId);
        new OrderDetailDialog(this, orderId, details).setVisible(true);
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "請先選擇要刪除的訂單");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "警告：刪除訂單會連同商品明細一併移除，確定嗎？", "刪除確認", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Integer id = (Integer) model.getValueAt(row, 0);
            orderService.delete(id);
            refreshTable();
        }
    }
}