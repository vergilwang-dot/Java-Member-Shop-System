package com.member.shop.controller;

import com.member.shop.dao.ProductDao;
import com.member.shop.dao.impl.ProductDaoImpl;
import com.member.shop.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.util.List;

public class AdminProductFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField nameField, categoryField, priceField, stockField, idField, descField;
    private ProductDao productDao = new ProductDaoImpl();
    private JFrame parentFrame;    

    public AdminProductFrame(JFrame parent) {
        this.parentFrame = parent; 
        
        setTitle("至尊購物系統 - 後台商品管理");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 900, 650);
        getContentPane().setLayout(new BorderLayout(10, 10));

        // --- 1. 上方：輸入表單區 ---
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("商品編輯"));
        
        idField = new JTextField(); idField.setEditable(false);
        nameField = new JTextField();
        categoryField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();
        descField = new JTextField(); 

        formPanel.add(new JLabel("商品 ID (自動):")); formPanel.add(idField);
        formPanel.add(new JLabel("商品名稱:")); formPanel.add(nameField);
        formPanel.add(new JLabel("分類:")); formPanel.add(categoryField);
        formPanel.add(new JLabel("價格:")); formPanel.add(priceField);
        formPanel.add(new JLabel("庫存:")); formPanel.add(stockField);
        formPanel.add(new JLabel("商品描述:")); formPanel.add(descField);
        
        getContentPane().add(formPanel, BorderLayout.NORTH);

        // --- 2. 中間：資料表格區 ---
        String[] columns = {"ID", "商品名稱", "分類", "價格", "庫存", "商品描述"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> syncTableToFields());
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 3. 下方：按鈕功能區 (分為左右兩側) ---
        JPanel bottomArea = new JPanel(new BorderLayout());
        
        // 商品管理按鈕 (靠左)
        JPanel productBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addBtn = new JButton("新增商品");
        JButton updateBtn = new JButton("修改選中");
        JButton deleteBtn = new JButton("刪除選中");
        JButton refreshBtn = new JButton("整理清單");
        productBtnPanel.add(addBtn); 
        productBtnPanel.add(updateBtn);
        productBtnPanel.add(deleteBtn); 
        productBtnPanel.add(refreshBtn);

        // 跳轉按鈕 (靠右)
        JPanel navBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton orderManageBtn = new JButton("訂單管理系統 →");
        orderManageBtn.setBackground(new Color(52, 73, 94));
        orderManageBtn.setForeground(Color.WHITE);
        navBtnPanel.add(orderManageBtn);

        bottomArea.add(productBtnPanel, BorderLayout.WEST);
        bottomArea.add(navBtnPanel, BorderLayout.EAST);
        getContentPane().add(bottomArea, BorderLayout.SOUTH);

        // --- 事件監聽 ---
        addBtn.addActionListener(e -> handleAdd());
        updateBtn.addActionListener(e -> handleUpdate());
        deleteBtn.addActionListener(e -> handleDelete());
        refreshBtn.addActionListener(e -> refreshTable());

        // 重點：跳轉到訂單管理
        orderManageBtn.addActionListener(e -> {
            new AdminOrderFrame(this).setVisible(true);
            this.setVisible(false); // 進入訂單管理時，暫時隱藏商品管理
        });
        
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (parentFrame != null) {
                    parentFrame.setVisible(true);
                }
            }
        });

        refreshTable();
    }


    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Product> products = productDao.findAll();
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock(), p.getDescription()
            });
        }
    }

    private void syncTableToFields() {
        int row = table.getSelectedRow();
        if (row != -1) {
            idField.setText(tableModel.getValueAt(row, 0).toString());
            nameField.setText(tableModel.getValueAt(row, 1).toString());
            categoryField.setText(tableModel.getValueAt(row, 2).toString());
            priceField.setText(tableModel.getValueAt(row, 3).toString());
            stockField.setText(tableModel.getValueAt(row, 4).toString());
            Object desc = tableModel.getValueAt(row, 5);
            descField.setText(desc != null ? desc.toString() : "");
        }
    }

    private void handleAdd() {
        try {
            Product p = new Product();
            p.setName(nameField.getText());
            p.setCategory(categoryField.getText());
            p.setPrice(new BigDecimal(priceField.getText()));
            p.setStock(Integer.parseInt(stockField.getText()));
            p.setDescription(descField.getText());
            productDao.add(p);
            refreshTable();
            clearFields();
            JOptionPane.showMessageDialog(this, "新增成功！");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "格式錯誤！"); }
    }

    private void handleUpdate() {
        if (idField.getText().isEmpty()) return;
        try {
            Product p = new Product();
            p.setId(Integer.parseInt(idField.getText()));
            p.setName(nameField.getText());
            p.setCategory(categoryField.getText());
            p.setPrice(new BigDecimal(priceField.getText()));
            p.setStock(Integer.parseInt(stockField.getText()));
            p.setDescription(descField.getText());
            productDao.update(p);
            refreshTable();
            JOptionPane.showMessageDialog(this, "修改成功！");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "修改失敗！"); }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        if (JOptionPane.showConfirmDialog(this, "確定刪除？", "警告", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            productDao.delete((Integer) tableModel.getValueAt(row, 0));
            refreshTable();
            clearFields();
        }
    }

    private void clearFields() {
        idField.setText(""); nameField.setText("");
        categoryField.setText(""); priceField.setText(""); 
        stockField.setText(""); descField.setText("");
    }
}