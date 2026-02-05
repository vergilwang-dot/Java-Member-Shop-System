package com.member.shop.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class OrderDetailDialog extends JDialog {
    public OrderDetailDialog(Frame owner, Integer orderId, List<Map<String, Object>> items) {
        // 設定為 Modal (true)，這會凍結後方的視窗，防止重複點擊
        super(owner, "訂單明細 - 編號：" + orderId, true);
        setSize(500, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // 設定欄位
        String[] columns = {"商品名稱", "購買單價", "數量", "小計"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // 填充資料 (直接使用 VIEW 算好的 subtotal)
        for (Map<String, Object> item : items) {
            model.addRow(new Object[]{
                item.get("name"),
                item.get("price"),
                item.get("quantity"),
                item.get("subtotal")
            });
        }

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 下方關閉按鈕
        JButton closeBtn = new JButton("關閉");
        closeBtn.addActionListener(e -> dispose());
        JPanel pnl = new JPanel();
        pnl.add(closeBtn);
        add(pnl, BorderLayout.SOUTH);
    }
}