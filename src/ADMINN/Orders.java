package ADMINN;

import USERS.login;
import USERS.userdashboard;
import config.config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Cursor;
import javax.swing.BorderFactory;
import javax.swing.*;
import java.awt.*;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author PC
 */
public class Orders extends javax.swing.JFrame {

    private int adminId;
    private boolean isUserView = false;
    private int selectedOrderId = -1;
    private int selectedRow = -1;
    private String fullName = "";
    private String email = "";
    private String contact = "";
    private String status = "";

public Orders(int adminId) {
    this.adminId = adminId;
    this.isUserView = false;
    initComponents();
    setLocationRelativeTo(null);
    refreshOrdersTable();
    applyCinemaTheme();
    setupTableSelection();
}

public Orders(int userId, boolean isUser) {
    this.adminId = userId;
    this.isUserView = isUser;
    // Fetch user info from database
    fetchUserInfo(userId);
    initComponents();
    setLocationRelativeTo(null);
    refreshOrdersTable();
    applyCinemaTheme();
    setupTableSelection();
}

    private Orders() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

// Add this method to fetch user info
private void fetchUserInfo(int userId) {
    try {
        Connection con = config.connectDB();
        String sql = "SELECT fullname, email, contact, status FROM users WHERE id = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setInt(1, userId);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            this.fullName = rs.getString("fullname");
            this.email = rs.getString("email");
            this.contact = rs.getString("contact");
            this.status = rs.getString("status");
        }
        rs.close();
        pst.close();
        con.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
}    
    private void setupTableSelection() {
        customer_table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedRow = customer_table.getSelectedRow();
                if (selectedRow >= 0) {
                    selectedOrderId = (int) customer_table.getValueAt(selectedRow, 0);
                }
            }
        });
    }
    
public void refreshOrdersTable() {
    try {
        Connection con = config.connectDB();
        String sql;
        PreparedStatement pst;
        
        if (isUserView) {
            sql = "SELECT o.id, p.movie_name, o.quantity, o.total_price, o.order_date, o.status, o.payment_method " +
                  "FROM orders o JOIN products p ON o.product_id = p.id " +
                  "WHERE o.user_id = ? ORDER BY o.order_date DESC";
            pst = con.prepareStatement(sql);
            pst.setInt(1, adminId);
        } else {
            sql = "SELECT o.id, u.fullname, p.movie_name, o.quantity, o.total_price, o.order_date, o.status, o.payment_method " +
                  "FROM orders o " +
                  "JOIN users u ON o.user_id = u.id " +
                  "JOIN products p ON o.product_id = p.id " +
                  "ORDER BY o.order_date DESC";
            pst = con.prepareStatement(sql);
        }
        
        ResultSet rs = pst.executeQuery();
        DefaultTableModel model = (DefaultTableModel) customer_table.getModel();
        model.setRowCount(0);
        
        if (isUserView) {
            String[] columns = {"Order ID", "Movie", "Quantity", "Total Price", "Order Date", "Status", "Payment Method"};
            model.setColumnIdentifiers(columns);
            
            while (rs.next()) {
                String paymentMethod = rs.getString("payment_method");
                if (paymentMethod == null) paymentMethod = "Cash";
                
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("movie_name"),
                    rs.getInt("quantity"),
                    "₱" + String.format("%.2f", rs.getDouble("total_price")),
                    rs.getString("order_date"),
                    rs.getString("status"),
                    paymentMethod
                });
            }
        } else {
            String[] columns = {"Order ID", "Customer Name", "Movie", "Quantity", "Total Price", "Order Date", "Status", "Payment Method"};
            model.setColumnIdentifiers(columns);
            
            while (rs.next()) {
                String paymentMethod = rs.getString("payment_method");
                if (paymentMethod == null) paymentMethod = "Cash";
                
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("fullname"),
                    rs.getString("movie_name"),
                    rs.getInt("quantity"),
                    "₱" + String.format("%.2f", rs.getDouble("total_price")),
                    rs.getString("order_date"),
                    rs.getString("status"),
                    paymentMethod
                });
            }
        }
        
        rs.close();
        pst.close();
        con.close();
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
    }
}

    private void searchOrders(String searchText) {
        try {
            Connection con = config.connectDB();
            PreparedStatement pst;
            ResultSet rs;
            
            if (searchText.isEmpty()) {
                refreshOrdersTable();
                return;
            }
            
            if (isUserView) {
                String sql = "SELECT o.id, p.movie_name, o.quantity, o.total_price, o.order_date, o.status " +
                            "FROM orders o JOIN products p ON o.product_id = p.id " +
                            "WHERE o.user_id = ? AND (p.movie_name LIKE ? OR o.status LIKE ?) " +
                            "ORDER BY o.order_date DESC";
                pst = con.prepareStatement(sql);
                pst.setInt(1, adminId);
                pst.setString(2, "%" + searchText + "%");
                pst.setString(3, "%" + searchText + "%");
            } else {
                String sql = "SELECT o.id, u.fullname, p.movie_name, o.quantity, o.total_price, o.order_date, o.status " +
                            "FROM orders o " +
                            "JOIN users u ON o.user_id = u.id " +
                            "JOIN products p ON o.product_id = p.id " +
                            "WHERE p.movie_name LIKE ? OR u.fullname LIKE ? OR o.status LIKE ? " +
                            "ORDER BY o.order_date DESC";
                pst = con.prepareStatement(sql);
                pst.setString(1, "%" + searchText + "%");
                pst.setString(2, "%" + searchText + "%");
                pst.setString(3, "%" + searchText + "%");
            }
            
            rs = pst.executeQuery();
            DefaultTableModel model = (DefaultTableModel) customer_table.getModel();
            model.setRowCount(0);
            
            if (isUserView) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("movie_name"),
                        rs.getInt("quantity"),
                        "₱" + String.format("%.2f", rs.getDouble("total_price")),
                        rs.getString("order_date"),
                        rs.getString("status")
                    });
                }
            } else {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("fullname"),
                        rs.getString("movie_name"),
                        rs.getInt("quantity"),
                        "₱" + String.format("%.2f", rs.getDouble("total_price")),
                        rs.getString("order_date"),
                        rs.getString("status")
                    });
                }
            }
            
            rs.close();
            pst.close();
            con.close();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    private void applyCinemaTheme() {
        customer_table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customer_table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        customer_table.getTableHeader().setBackground(new Color(220, 20, 60));
        customer_table.getTableHeader().setForeground(Color.WHITE);
        customer_table.setRowHeight(30);
        customer_table.setBackground(new Color(30, 30, 30));
        customer_table.setForeground(Color.WHITE);
        customer_table.setSelectionBackground(new Color(255, 69, 0));
        customer_table.setSelectionForeground(Color.WHITE);
        
        JButton[] buttons = {jButton2, jButton3, jButton4, jButton5, jButton6, Add, Update, Delete};
        for (JButton btn : buttons) {
            if (btn != null) {
                btn.setBackground(new Color(220, 20, 60));
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setFocusPainted(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
                
                btn.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        btn.setBackground(new Color(255, 69, 0));
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        btn.setBackground(new Color(220, 20, 60));
                    }
                });
            }
        }
        
        JLabel[] labels = {jLabel5, jLabel7, jLabel10, jLabel11};
        for (JLabel label : labels) {
            if (label != null) {
                label.setForeground(new Color(255, 215, 0));
                label.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
        }
        
        search.setBackground(new Color(50, 50, 50));
        search.setForeground(Color.WHITE);
        search.setCaretColor(Color.WHITE);
        search.setBorder(BorderFactory.createLineBorder(new Color(220, 20, 60), 1));
    }
    
private void showAddOrderDialog() {
    JDialog dialog = new JDialog(this, "🎬 ADD NEW ORDER", true);
    dialog.setSize(600, 620);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(null);
    dialog.getContentPane().setBackground(new Color(20, 20, 35));
    
    JLabel titleLabel = new JLabel("🎟️ CREATE NEW ORDER", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(new Color(255, 215, 0));
    titleLabel.setBounds(0, 20, 600, 45);
    dialog.add(titleLabel);
    
    // User Selection (Customer)
    JLabel userLabel = new JLabel("Select Customer:");
    userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    userLabel.setForeground(Color.WHITE);
    userLabel.setBounds(50, 85, 150, 25);
    dialog.add(userLabel);
    
    JComboBox<String> userCombo = new JComboBox<>();
    userCombo.setBounds(50, 115, 500, 40);
    userCombo.setBackground(new Color(50, 50, 50));
    userCombo.setForeground(Color.WHITE);
    userCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    dialog.add(userCombo);
    
    loadUsersToCombo(userCombo);
    
    // Customer Details Display
    JPanel detailsPanel = new JPanel();
    detailsPanel.setLayout(null);
    detailsPanel.setBackground(new Color(30, 30, 45));
    detailsPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
    detailsPanel.setBounds(50, 170, 500, 120);
    dialog.add(detailsPanel);
    
    JLabel nameTitle = new JLabel("Name:");
    nameTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
    nameTitle.setForeground(new Color(255, 215, 0));
    nameTitle.setBounds(15, 10, 100, 20);
    detailsPanel.add(nameTitle);
    
    JLabel nameValue = new JLabel("-");
    nameValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    nameValue.setForeground(Color.WHITE);
    nameValue.setBounds(15, 32, 470, 20);
    detailsPanel.add(nameValue);
    
    JLabel emailTitle = new JLabel("Email:");
    emailTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
    emailTitle.setForeground(new Color(255, 215, 0));
    emailTitle.setBounds(15, 55, 100, 20);
    detailsPanel.add(emailTitle);
    
    JLabel emailValue = new JLabel("-");
    emailValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    emailValue.setForeground(Color.WHITE);
    emailValue.setBounds(15, 77, 470, 20);
    detailsPanel.add(emailValue);
    
    JLabel contactTitle = new JLabel("Contact:");
    contactTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
    contactTitle.setForeground(new Color(255, 215, 0));
    contactTitle.setBounds(250, 55, 100, 20);
    detailsPanel.add(contactTitle);
    
    JLabel contactValue = new JLabel("-");
    contactValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    contactValue.setForeground(Color.WHITE);
    contactValue.setBounds(250, 77, 235, 20);
    detailsPanel.add(contactValue);
    
    // Movie Selection
    JLabel movieLabel = new JLabel("Select Movie:");
    movieLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    movieLabel.setForeground(Color.WHITE);
    movieLabel.setBounds(50, 310, 150, 25);
    dialog.add(movieLabel);
    
    JComboBox<String> movieCombo = new JComboBox<>();
    movieCombo.setBounds(50, 340, 500, 40);
    movieCombo.setBackground(new Color(50, 50, 50));
    movieCombo.setForeground(Color.WHITE);
    movieCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    dialog.add(movieCombo);
    
    loadMoviesToCombo(movieCombo);
    
    // Price Display
    JLabel priceLabel = new JLabel("Price:");
    priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    priceLabel.setForeground(Color.WHITE);
    priceLabel.setBounds(50, 410, 100, 25);
    dialog.add(priceLabel);
    
    JTextField priceField = new JTextField();
    priceField.setBounds(50, 440, 500, 40);
    priceField.setBackground(new Color(50, 50, 50));
    priceField.setForeground(new Color(255, 215, 0));
    priceField.setFont(new Font("Segoe UI", Font.BOLD, 16));
    priceField.setEditable(false);
    dialog.add(priceField);
    
    // Update user details when selection changes
    userCombo.addActionListener(e -> {
        String selected = (String) userCombo.getSelectedItem();
        if (selected != null) {
            String[] parts = selected.split("\\|");
            if (parts.length >= 3) {
                nameValue.setText(parts[0].trim());
                emailValue.setText(parts[1].trim());
                contactValue.setText(parts[2].trim());
            }
        }
    });
    
    // Update price when movie changes
    movieCombo.addActionListener(e -> {
        String selected = (String) movieCombo.getSelectedItem();
        if (selected != null && selected.contains("₱")) {
            String[] parts = selected.split(" - ₱");
            if (parts.length > 1) {
                priceField.setText("₱" + parts[1]);
            }
        }
    });
    
    // Buttons
    JButton payNowBtn = new JButton("💳 PAY NOW");
    payNowBtn.setBounds(120, 520, 160, 45);
    payNowBtn.setBackground(new Color(220, 20, 60));
    payNowBtn.setForeground(Color.WHITE);
    payNowBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    payNowBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    dialog.add(payNowBtn);
    
    JButton cancelBtn = new JButton("❌ CANCEL");
    cancelBtn.setBounds(320, 520, 160, 45);
    cancelBtn.setBackground(new Color(100, 100, 100));
    cancelBtn.setForeground(Color.WHITE);
    cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    dialog.add(cancelBtn);
    
    payNowBtn.addActionListener(e -> {
        if (userCombo.getSelectedIndex() == -1 || movieCombo.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(dialog, "Please select customer and movie!");
            return;
        }
        
        String selectedUser = (String) userCombo.getSelectedItem();
        int userId = Integer.parseInt(selectedUser.split("\\.")[0]);
        String customerName = nameValue.getText();
        String customerEmail = emailValue.getText();
        
        String movieData = (String) movieCombo.getSelectedItem();
        String[] parts = movieData.split("\\.");
        int productId = Integer.parseInt(parts[0]);
        String movieName = parts[1].split(" - ")[0];
        
        String priceText = priceField.getText().replace("₱", "");
        double price = Double.parseDouble(priceText);
        
        // Show Payment Dialog
        showPaymentDialog(dialog, userId, productId, price, movieName, customerName, customerEmail);
    });
    
    cancelBtn.addActionListener(e -> dialog.dispose());
    
    dialog.setVisible(true);
}

private void showPaymentDialog(JDialog parentDialog, int userId, int productId, double amount, String movieName, String customerName, String customerEmail) {
    JDialog paymentDialog = new JDialog(parentDialog, "💳 PAYMENT DETAILS", true);
    paymentDialog.setSize(500, 550);
    paymentDialog.setLocationRelativeTo(parentDialog);
    paymentDialog.setLayout(null);
    paymentDialog.getContentPane().setBackground(new Color(20, 20, 35));
    
    JLabel titleLabel = new JLabel("💳 COMPLETE PAYMENT", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    titleLabel.setForeground(new Color(255, 215, 0));
    titleLabel.setBounds(0, 20, 500, 40);
    paymentDialog.add(titleLabel);
    
    // Order Summary Panel
    JPanel summaryPanel = new JPanel();
    summaryPanel.setLayout(null);
    summaryPanel.setBackground(new Color(30, 30, 45));
    summaryPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
    summaryPanel.setBounds(30, 80, 440, 150);
    paymentDialog.add(summaryPanel);
    
    JLabel summaryTitle = new JLabel("ORDER SUMMARY", SwingConstants.CENTER);
    summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
    summaryTitle.setForeground(new Color(255, 215, 0));
    summaryTitle.setBounds(0, 10, 440, 30);
    summaryPanel.add(summaryTitle);
    
    JLabel movieTitleLabel = new JLabel("Movie:");
    movieTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    movieTitleLabel.setForeground(Color.WHITE);
    movieTitleLabel.setBounds(20, 50, 80, 25);
    summaryPanel.add(movieTitleLabel);
    
    JLabel movieValueLabel = new JLabel(movieName);
    movieValueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    movieValueLabel.setForeground(Color.WHITE);
    movieValueLabel.setBounds(100, 50, 320, 25);
    summaryPanel.add(movieValueLabel);
    
    JLabel amountTitleLabel = new JLabel("Amount:");
    amountTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    amountTitleLabel.setForeground(Color.WHITE);
    amountTitleLabel.setBounds(20, 85, 80, 25);
    summaryPanel.add(amountTitleLabel);
    
    JLabel amountValueLabel = new JLabel("₱" + String.format("%.2f", amount));
    amountValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    amountValueLabel.setForeground(new Color(255, 215, 0));
    amountValueLabel.setBounds(100, 85, 150, 25);
    summaryPanel.add(amountValueLabel);
    
    // Payment Method Selection
    JLabel methodLabel = new JLabel("Payment Method:");
    methodLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    methodLabel.setForeground(Color.WHITE);
    methodLabel.setBounds(30, 260, 150, 25);
    paymentDialog.add(methodLabel);
    
    JComboBox<String> paymentMethodCombo = new JComboBox<>();
    paymentMethodCombo.setBounds(30, 295, 440, 40);
    paymentMethodCombo.setBackground(new Color(50, 50, 50));
    paymentMethodCombo.setForeground(Color.WHITE);
    paymentMethodCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    paymentMethodCombo.addItem("💵 Cash");
    paymentMethodCombo.addItem("💳 Credit Card");
    paymentMethodCombo.addItem("📱 GCash");
    paymentMethodCombo.addItem("🏦 Bank Transfer");
    paymentDialog.add(paymentMethodCombo);
    
    // Payment Status (Pending until Admin approves)
    JLabel statusLabel = new JLabel("Payment Status: ⏳ PENDING (Awaiting Admin Approval)");
    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    statusLabel.setForeground(new Color(255, 200, 0));
    statusLabel.setBounds(30, 360, 440, 30);
    paymentDialog.add(statusLabel);
    
    // Buttons
    JButton confirmBtn = new JButton("✅ CONFIRM ORDER");
    confirmBtn.setBounds(100, 430, 280, 45);
    confirmBtn.setBackground(new Color(220, 20, 60));
    confirmBtn.setForeground(Color.WHITE);
    confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    confirmBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    paymentDialog.add(confirmBtn);
    
    confirmBtn.addActionListener(e -> {
        String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
        
        try {
            Connection con = config.connectDB();
            // Insert order with PENDING status (awaiting admin approval)
            String sql = "INSERT INTO orders (user_id, product_id, quantity, total_price, status, payment_method) VALUES (?, ?, 1, ?, 'Pending', ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, userId);
            pst.setInt(2, productId);
            pst.setDouble(3, amount);
            pst.setString(4, paymentMethod);
            pst.executeUpdate();
            pst.close();
            con.close();
            
            JOptionPane.showMessageDialog(paymentDialog, 
                "✅ Order placed successfully!\n\n" +
                "Movie: " + movieName + "\n" +
                "Amount: ₱" + String.format("%.2f", amount) + "\n" +
                "Payment Method: " + paymentMethod + "\n\n" +
                "Your order is pending admin approval.\n" +
                "You will be notified once payment is confirmed.");
            
            paymentDialog.dispose();
            parentDialog.dispose();
            refreshOrdersTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(paymentDialog, "Error: " + ex.getMessage());
        }
    });
    
    paymentDialog.setVisible(true);
}
    private void updateTotal(JTextField priceField, JSpinner qtySpinner, JTextField totalField) {
        try {
            String priceText = priceField.getText().replace("₱", "");
            double price = Double.parseDouble(priceText);
            int qty = (int) qtySpinner.getValue();
            double total = price * qty;
            if (totalField != null) {
                totalField.setText("₱" + String.format("%.2f", total));
            }
        } catch (Exception e) {}
    }
    
private void loadUsersToCombo(JComboBox<String> combo) {
    try {
        Connection con = config.connectDB();
        String sql;
        PreparedStatement pst;
        
        if (isUserView) {
            // User view - show only the logged-in user
            sql = "SELECT id, fullname, email, contact FROM users WHERE id = ?";
            pst = con.prepareStatement(sql);
            pst.setInt(1, adminId);
        } else {
            // Admin view - show all users
            sql = "SELECT id, fullname, email, contact FROM users WHERE role='user'";
            pst = con.prepareStatement(sql);
        }
        
        ResultSet rs = pst.executeQuery();
        
        while (rs.next()) {
            combo.addItem(rs.getInt("id") + ". " + rs.getString("fullname") + " | " + rs.getString("email") + " | " + rs.getString("contact"));
        }
        rs.close();
        pst.close();
        con.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    private void loadMoviesToCombo(JComboBox<String> combo) {
        try {
            Connection con = config.connectDB();
            String sql = "SELECT id, movie_name, price FROM products WHERE status='Available'";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                combo.addItem(rs.getInt("id") + "." + rs.getString("movie_name") + " - ₱" + rs.getDouble("price"));
            }
            rs.close();
            pst.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
private void showUpdateOrderDialog() {
    if (selectedOrderId == -1) {
        JOptionPane.showMessageDialog(this, "Please select an order to update!");
        return;
    }
    
    JDialog dialog = new JDialog(this, "✏️ UPDATE ORDER", true);
    dialog.setSize(550, 650);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(null);
    dialog.getContentPane().setBackground(new Color(20, 20, 35));
    
    JLabel titleLabel = new JLabel("🎬 UPDATE ORDER", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    titleLabel.setForeground(new Color(255, 215, 0));
    titleLabel.setBounds(0, 20, 550, 40);
    dialog.add(titleLabel);
    
    try {
        Connection con = config.connectDB();
        String sql = "SELECT o.*, u.fullname, u.email, u.contact, p.movie_name, p.price, p.id as product_id FROM orders o " +
                    "JOIN users u ON o.user_id = u.id " +
                    "JOIN products p ON o.product_id = p.id WHERE o.id = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setInt(1, selectedOrderId);
        ResultSet rs = pst.executeQuery();
        
        if (rs.next()) {
            final int currentProductId = rs.getInt("product_id");
            final double fixedPrice = rs.getDouble("price");
            final int currentUserId = rs.getInt("user_id");
            
            // Customer Name (Non-editable)
            JLabel customerLabel = new JLabel("Customer Name:");
            customerLabel.setBounds(50, 80, 150, 25);
            customerLabel.setForeground(Color.WHITE);
            customerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(customerLabel);
            
            JTextField customerField = new JTextField(rs.getString("fullname"));
            customerField.setBounds(50, 110, 450, 40);
            customerField.setEditable(false);
            customerField.setBackground(new Color(50, 50, 50));
            customerField.setForeground(Color.WHITE);
            dialog.add(customerField);
            
            // Email (Editable)
            JLabel emailLabel = new JLabel("Email:");
            emailLabel.setBounds(50, 165, 150, 25);
            emailLabel.setForeground(Color.WHITE);
            emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(emailLabel);
            
            JTextField emailField = new JTextField(rs.getString("email"));
            emailField.setBounds(50, 195, 450, 40);
            emailField.setBackground(new Color(50, 50, 50));
            emailField.setForeground(Color.WHITE);
            dialog.add(emailField);
            
            // Contact (Editable)
            JLabel contactLabel = new JLabel("Contact Number:");
            contactLabel.setBounds(50, 250, 150, 25);
            contactLabel.setForeground(Color.WHITE);
            contactLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(contactLabel);
            
            JTextField contactField = new JTextField(rs.getString("contact"));
            contactField.setBounds(50, 280, 450, 40);
            contactField.setBackground(new Color(50, 50, 50));
            contactField.setForeground(Color.WHITE);
            dialog.add(contactField);
            
            // Movie Selection (Editable)
            JLabel movieLabel = new JLabel("Movie:");
            movieLabel.setBounds(50, 335, 150, 25);
            movieLabel.setForeground(Color.WHITE);
            movieLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(movieLabel);
            
            JComboBox<String> movieCombo = new JComboBox<>();
            movieCombo.setBounds(50, 365, 450, 40);
            movieCombo.setBackground(new Color(50, 50, 50));
            movieCombo.setForeground(Color.WHITE);
            movieCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            dialog.add(movieCombo);
            
            // Load movies
            loadMoviesToCombo(movieCombo);
            
            // Select current movie
            String currentMovie = rs.getString("movie_name");
            for (int i = 0; i < movieCombo.getItemCount(); i++) {
                if (movieCombo.getItemAt(i).contains(currentMovie)) {
                    movieCombo.setSelectedIndex(i);
                    break;
                }
            }
            
            // Price Display
            JLabel priceLabel = new JLabel("Price:");
            priceLabel.setBounds(50, 420, 150, 25);
            priceLabel.setForeground(Color.WHITE);
            priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(priceLabel);
            
            JTextField priceField = new JTextField("₱" + fixedPrice);
            priceField.setBounds(50, 450, 450, 40);
            priceField.setEditable(false);
            priceField.setBackground(new Color(50, 50, 50));
            priceField.setForeground(new Color(255, 215, 0));
            priceField.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dialog.add(priceField);
            
            // Update price when movie changes
            movieCombo.addActionListener(e -> {
                String selected = (String) movieCombo.getSelectedItem();
                if (selected != null && selected.contains("₱")) {
                    String[] parts = selected.split(" - ₱");
                    if (parts.length > 1) {
                        priceField.setText("₱" + parts[1]);
                    }
                }
            });
            
            JButton updateBtn = new JButton("💾 UPDATE ORDER");
            updateBtn.setBounds(150, 520, 250, 45);
            updateBtn.setBackground(new Color(220, 20, 60));
            updateBtn.setForeground(Color.WHITE);
            updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            updateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dialog.add(updateBtn);
            
            updateBtn.addActionListener(e -> {
                String newEmail = emailField.getText().trim();
                String newContact = contactField.getText().trim();
                
                // Get selected movie
                String selectedMovie = (String) movieCombo.getSelectedItem();
                String[] movieParts = selectedMovie.split("\\.");
                int newProductId = Integer.parseInt(movieParts[0]);
                String priceText = priceField.getText().replace("₱", "");
                double newPrice = Double.parseDouble(priceText);
                
                if (newEmail.isEmpty() || newContact.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields!");
                    return;
                }
                
                try {
                    Connection conn2 = config.connectDB();
                    
                    // Update user information
                    String updateUserSql = "UPDATE users SET email = ?, contact = ? WHERE id = ?";
                    PreparedStatement updateUserStmt = conn2.prepareStatement(updateUserSql);
                    updateUserStmt.setString(1, newEmail);
                    updateUserStmt.setString(2, newContact);
                    updateUserStmt.setInt(3, currentUserId);
                    updateUserStmt.executeUpdate();
                    updateUserStmt.close();
                    
                    // Update order with new product and price
                    String updateOrderSql = "UPDATE orders SET product_id = ?, total_price = ? WHERE id = ?";
                    PreparedStatement updateOrderStmt = conn2.prepareStatement(updateOrderSql);
                    updateOrderStmt.setInt(1, newProductId);
                    updateOrderStmt.setDouble(2, newPrice);
                    updateOrderStmt.setInt(3, selectedOrderId);
                    updateOrderStmt.executeUpdate();
                    updateOrderStmt.close();
                    
                    conn2.close();
                    
                    JOptionPane.showMessageDialog(dialog, "✅ Order updated successfully!\nMovie and contact information updated!");
                    dialog.dispose();
                    refreshOrdersTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
            });
        }
        rs.close();
        pst.close();
        con.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(dialog, "Error loading order: " + e.getMessage());
    }
    
    dialog.setVisible(true);
}

    private void showDeleteConfirmation() {
        if (selectedOrderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "⚠️ Are you sure you want to delete this order?\n\nThis action cannot be undone!",
            "Delete Order", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = config.connectDB();
                String sql = "DELETE FROM orders WHERE id = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, selectedOrderId);
                int deleted = pst.executeUpdate();
                pst.close();
                con.close();
                
                if (deleted > 0) {
                    JOptionPane.showMessageDialog(this, "✅ Order deleted successfully!");
                    refreshOrdersTable();
                    selectedOrderId = -1;
                    selectedRow = -1;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting order: " + e.getMessage());
            }
        }
    }

    // ================= GENERATED BUTTON ACTIONS =================

    
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
    if (isUserView) {
        new Profile(adminId, fullName, email, contact, status, true).setVisible(true);
    } else {
        new Profile(adminId, fullName, email, contact, status).setVisible(true);
    }
    dispose();
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new login().setVisible(true);
            dispose();
        }
    }

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {
    if (isUserView) {
        new userdashboard(adminId).setVisible(true);
    } else {
        new admindashboard(adminId).setVisible(true);
    }
    dispose();
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
    if (isUserView) {
        new products(adminId, true).setVisible(true);
    } else {
        new products(adminId).setVisible(true);
    }
    dispose();
    }

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {
        refreshOrdersTable();
    }

    private void jLabel10MouseClicked(java.awt.event.MouseEvent evt) {
        refreshOrdersTable();
        search.setText("");
    }

    private void jLabel11MouseClicked(java.awt.event.MouseEvent evt) {
        if (isUserView) {
            new userdashboard(adminId).setVisible(true);
        } else {
            new admindashboard(adminId).setVisible(true);
        }
        dispose();
    }

    private void jLabel7MouseClicked(java.awt.event.MouseEvent evt) {
        searchOrders(search.getText().trim());
    }

    private void searchKeyPressed(java.awt.event.KeyEvent evt) {
        searchOrders(search.getText().trim());
    }

    private void accountprofileMouseClicked(java.awt.event.MouseEvent evt) {}
    private void customer_tableMouseClicked(java.awt.event.MouseEvent evt) {}
    private void searchActionPerformed(java.awt.event.ActionEvent evt) {}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        landing = new javax.swing.JPanel();
        content = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        logoo = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        dashboard = new javax.swing.JPanel();
        accountprofile = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        customer_table = new javax.swing.JTable();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        Add = new javax.swing.JButton();
        Update = new javax.swing.JButton();
        Delete = new javax.swing.JButton();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1000, 600));

        landing.setLayout(null);

        content.setOpaque(false);
        content.setPreferredSize(new java.awt.Dimension(1000, 600));
        content.setLayout(null);

        header.setBackground(new java.awt.Color(10, 10, 10));
        header.setOpaque(false);
        header.setLayout(null);

        logo.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        logo.setForeground(new java.awt.Color(255, 50, 50));
        logo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logo.setText("CINEMA");
        logo.setPreferredSize(new java.awt.Dimension(150, 40));
        header.add(logo);
        logo.setBounds(80, 30, 150, 40);

        logoo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Untitled_design__4_-removebg-preview.png"))); // NOI18N
        logoo.setPreferredSize(new java.awt.Dimension(40, 14));
        header.add(logoo);
        logoo.setBounds(30, 10, 110, 80);

        content.add(header);
        header.setBounds(0, 0, 1000, 90);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 140, 0), 2));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jButton3.setBackground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Logout");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 410, 120, 30));

        jButton6.setBackground(new java.awt.Color(255, 255, 255));
        jButton6.setText("Orders");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 310, 100, 40));

        jButton5.setBackground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Products");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 230, 100, 40));

        jButton4.setBackground(new java.awt.Color(255, 255, 255));
        jButton4.setText("Home");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, 100, 40));

        jButton2.setBackground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Profile");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        content.add(jPanel1);
        jPanel1.setBounds(0, 90, 180, 510);

        dashboard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 140, 0), 2));
        dashboard.setOpaque(false);
        dashboard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        accountprofile.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(250, 140, 0), 2));
        accountprofile.setOpaque(false);
        accountprofile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                accountprofileMouseClicked(evt);
            }
        });
        accountprofile.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        customer_table.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        customer_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        customer_table.setFocusable(false);
        customer_table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        customer_table.setOpaque(false);
        customer_table.setRowHeight(20);
        customer_table.setSelectionBackground(new java.awt.Color(153, 153, 255));
        customer_table.getTableHeader().setReorderingAllowed(false);
        customer_table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                customer_tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(customer_table);

        accountprofile.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, 740, 300));

        jLabel10.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 0));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("REFRESH");
        jLabel10.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel10MouseClicked(evt);
            }
        });
        accountprofile.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 90, 80, 30));

        jLabel11.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 0));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("BACK");
        jLabel11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel11MouseClicked(evt);
            }
        });
        accountprofile.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 90, 50, 30));

        jLabel7.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 0));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("SEARCH BY NAME OF THE PRODUCTS");
        jLabel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel7MouseClicked(evt);
            }
        });
        accountprofile.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 90, 250, 30));

        search.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        search.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        search.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 255, 51)));
        search.setOpaque(false);
        search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchActionPerformed(evt);
            }
        });
        search.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                searchKeyPressed(evt);
            }
        });
        accountprofile.add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 90, 190, 30));

        jLabel5.setBackground(new java.awt.Color(255, 255, 51));
        jLabel5.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 0));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("SEARCH");
        accountprofile.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 90, 80, 30));

        Add.setBackground(new java.awt.Color(255, 255, 255));
        Add.setText("ADD");
        Add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddActionPerformed(evt);
            }
        });
        accountprofile.add(Add, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 440, 100, 40));

        Update.setBackground(new java.awt.Color(255, 255, 255));
        Update.setText("UPDATE");
        Update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UpdateActionPerformed(evt);
            }
        });
        accountprofile.add(Update, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 440, 100, 40));

        Delete.setBackground(new java.awt.Color(255, 255, 255));
        Delete.setText("DELETE");
        Delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteActionPerformed(evt);
            }
        });
        accountprofile.add(Delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 440, 100, 40));

        dashboard.add(accountprofile, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 820, 510));

        content.add(dashboard);
        dashboard.setBounds(180, 90, 820, 510);

        background.setFont(new java.awt.Font("Tahoma", 2, 20)); // NOI18N
        background.setForeground(new java.awt.Color(255, 140, 0));
        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/qe.jpg"))); // NOI18N
        background.setText("Dashboard");
        background.setToolTipText("");
        background.setMaximumSize(new java.awt.Dimension(1000, 600));
        background.setPreferredSize(new java.awt.Dimension(1000, 600));
        content.add(background);
        background.setBounds(0, 0, 1000, 600);

        landing.add(content);
        content.setBounds(0, 0, 1000, 600);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1000, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(landing, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(landing, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void AddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddActionPerformed
            showAddOrderDialog();
    }//GEN-LAST:event_AddActionPerformed

    private void UpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateActionPerformed
        showUpdateOrderDialog();
    }//GEN-LAST:event_UpdateActionPerformed

    private void DeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteActionPerformed
        showDeleteConfirmation();
    }//GEN-LAST:event_DeleteActionPerformed

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {
        searchOrders(search.getText().trim());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Add;
    private javax.swing.JButton Delete;
    private javax.swing.JButton Update;
    private javax.swing.JPanel accountprofile;
    private javax.swing.JLabel background;
    private javax.swing.JPanel content;
    private javax.swing.JTable customer_table;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel header;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel landing;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel logoo;
    private javax.swing.JTextField search;
    // End of variables declaration//GEN-END:variables

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Orders().setVisible(true));
    }
}
