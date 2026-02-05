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

public class OrderHistoryDialog extends JDialog {
    private JTable table;
    private DefaultTableModel model;
    private OrderService orderService = new OrderServiceImpl();
    // 為了查詢明細，直接引入 OrderDao (或透過 OrderService 轉發)
    private OrderDao orderDao = new OrderDaoImpl();

    public OrderHistoryDialog(Frame owner, Integer memberId) {
        super(owner, "訂單歷史紀錄", true);
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // 1. 表格設定 (禁止編輯)
        String[] columns = {"訂單編號", "金額", "時間"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // --- 關鍵：加入雙擊監聽器 ---
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // ClickCount == 2 代表雙擊
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    handleShowDetail(owner);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 載入資料
        loadData(memberId);

        // 底部提示與關閉按鈕
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel hintLabel = new JLabel(" ※ 雙擊訂單列可查看商品明細", JLabel.CENTER);
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 12));
        
        JButton closeBtn = new JButton("關閉視窗");
        closeBtn.addActionListener(e -> dispose());
        
        bottomPanel.add(hintLabel, BorderLayout.NORTH);
        bottomPanel.add(closeBtn, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 處理顯示明細的邏輯
     */
    private void handleShowDetail(Frame owner) {
        int row = table.getSelectedRow();
        // 取得該列第 0 欄的訂單 ID
        Integer orderId = (Integer) table.getValueAt(row, 0);
        
        // 呼叫 Dao 透過 VIEW 抓取資料
        List<Map<String, Object>> details = orderDao.findOrderDetails(orderId);
        
        if (details != null && !details.isEmpty()) {
            // 彈出明細對話框
            new OrderDetailDialog(owner, orderId, details).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "無法載入訂單明細內容。");
        }
    }

    private void loadData(Integer memberId) {
        // 清空舊資料
        model.setRowCount(0);
        List<Order> orders = orderService.getHistory(memberId);
        for (Order o : orders) {
            model.addRow(new Object[]{
                o.getId(), 
                o.getTotalPrice(), 
                o.getCreatedAt()
            });
        }
    }
}