package com.member.shop.controller;

import com.member.shop.dao.ProductDao;
import com.member.shop.dao.impl.ProductDaoImpl;
import com.member.shop.model.Member;
import com.member.shop.model.Product;
import com.member.shop.model.Order;
import com.member.shop.service.OrderService;
import com.member.shop.service.impl.OrderServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ShopPanel extends JPanel {
    private MainFrame frame;
    private JLabel welcomeLabel, balanceLabel, timeLabel;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JButton adminBtn, checkoutBtn, clearCartBtn;
    private ProductDao productDao = new ProductDaoImpl();
    private OrderService orderService = new OrderServiceImpl();
    
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private Map<Integer, Integer> tempCart = new HashMap<>();

    public ShopPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        // --- 1. 頂部資訊列 ---
        JPanel topBar = new JPanel(new BorderLayout()); 
        topBar.setBackground(new Color(245, 245, 245));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // 左側容器：使用垂直 Box，讓時間顯示在下方
        Box leftInfo = Box.createVerticalBox();
        
        // 第一列：歡迎語 + 餘額
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        firstRow.setOpaque(false);
        
        welcomeLabel = new JLabel("請先登入");
        welcomeLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
        
        balanceLabel = new JLabel(" | 當前餘額: $0.00");
        balanceLabel.setForeground(new Color(39, 174, 96));
        balanceLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
        
        firstRow.add(welcomeLabel);
        firstRow.add(balanceLabel);

        // 第二列：時間
        timeLabel = new JLabel("系統時間: 載入中...");
        timeLabel.setForeground(Color.GRAY);
        timeLabel.setFont(new Font("Monospaced", Font.PLAIN, 13));
        
        leftInfo.add(firstRow);
        leftInfo.add(Box.createVerticalStrut(5)); 
        leftInfo.add(timeLabel);

        Timer timer = new Timer(1000, e -> {
            timeLabel.setText("系統時間: " + LocalDateTime.now().format(dtf));
        });
        timer.start();

        // 右側容器：功能按鈕
        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);

        // 【修正】管理按鈕事件：彈出選擇視窗
        adminBtn = new JButton("進入管理後台");
        adminBtn.setVisible(false);
        adminBtn.addActionListener(e -> {
            String[] options = {"商品管理", "會員管理", "取消"};
            int choice = JOptionPane.showOptionDialog(
                this, 
                "請選擇欲管理的項目：", 
                "管理員功能選單", 
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                options, 
                options[0]
            );

            MainFrame mainFrame = (MainFrame) SwingUtilities.getWindowAncestor(this);
            if (choice == 0) { // 商品管理
                AdminProductFrame adminProdFrame = new AdminProductFrame(mainFrame);
                adminProdFrame.setVisible(true);
                mainFrame.setVisible(false);
            } else if (choice == 1) { // 會員管理
                AdminMemberFrame adminMemFrame = new AdminMemberFrame(mainFrame);
                adminMemFrame.setVisible(true);
                mainFrame.setVisible(false);
            }
        });

        JButton logoutBtn = new JButton("登出系統");
        logoutBtn.addActionListener(e -> frame.logout());

        rightBtns.add(adminBtn);
        rightBtns.add(logoutBtn);

        topBar.add(leftInfo, BorderLayout.WEST);
        topBar.add(rightBtns, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 2. 中間商品表格 ---
        String[] columns = {"ID", "商品名稱", "分類", "價格", "庫存"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = productTable.getSelectedRow();
                    if (row != -1) handleAddToCart(row);
                }
            }
        });
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // --- 3. 底部功能列 ---
        JPanel bottomBar = new JPanel(new GridLayout(1, 3, 10, 0));
        JButton historyBtn = new JButton("查看歷史訂單");
        historyBtn.addActionListener(e -> new OrderHistoryDialog(frame, frame.getCurrentMember().getId()).setVisible(true));
        
        clearCartBtn = new JButton("清空購物車");
        clearCartBtn.addActionListener(e -> {
            tempCart.clear();
            updateCheckoutButton();
        });
        
        checkoutBtn = new JButton("結帳 (0)");
        checkoutBtn.setBackground(new Color(52, 152, 219));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.addActionListener(e -> handleFinalCheckout());
        
        bottomBar.add(historyBtn);
        bottomBar.add(clearCartBtn);
        bottomBar.add(checkoutBtn);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private void handleAddToCart(int row) {
        Integer pId = (Integer) tableModel.getValueAt(row, 0);
        String pName = (String) tableModel.getValueAt(row, 1);
        String input = JOptionPane.showInputDialog(this, "要把幾個 [" + pName + "] 加入購物車？", "1");
        if (input != null) {
            try {
                int qty = Integer.parseInt(input);
                if (qty <= 0) return;
                tempCart.put(pId, tempCart.getOrDefault(pId, 0) + qty);
                updateCheckoutButton();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "請輸入正確數字");
            }
        }
    }

    private void updateCheckoutButton() {
        int totalItems = tempCart.values().stream().mapToInt(Integer::intValue).sum();
        checkoutBtn.setText("一鍵結帳 (已選 " + totalItems + " 件商品)");
    }

    private void handleFinalCheckout() {
        if (tempCart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "購物車是空的！");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "確定要購買嗎？", "結帳確認", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Member currentMember = frame.getCurrentMember();
            Order order = orderService.checkout(currentMember, tempCart);
            if (order != null && order.getId() != null) {
                JOptionPane.showMessageDialog(this, "購買成功！訂單編號：" + order.getId());
                tempCart.clear();
                initData(currentMember); 
                updateCheckoutButton();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "購買失敗: " + ex.getMessage());
        }
    }

    public void initData(Member member) {
        welcomeLabel.setText("歡迎，" + member.getUsername() + " [" + member.getLevel() + "]");
        DecimalFormat df = new DecimalFormat("#,##0.00");
        balanceLabel.setText(" | 當前餘額: $" + df.format(member.getBalance()));
        timeLabel.setText("系統時間: " + LocalDateTime.now().format(dtf));
        adminBtn.setVisible(member.isAdmin());
        refreshProductTable();
    }

    private void refreshProductTable() {
        tableModel.setRowCount(0);
        List<Product> products = productDao.findAll();
        for (Product p : products) {
            tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock()});
        }
    }
}