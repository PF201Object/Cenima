package ADMINN;

import config.config;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class admindashboard extends javax.swing.JFrame {

    private int adminId;
    private final String fullName;
    private final String email;
    private final String contact;
    private final String status;

    // Dashboard Components
    private JLabel welcomeLabel = new JLabel();
    private JLabel totalUsersCount = new JLabel();
    private JLabel totalProductsCount = new JLabel();
    private JLabel totalOrdersCount = new JLabel();
    private JLabel todayRevenueLabel = new JLabel();
    private JLabel totalRevenueLabel = new JLabel();
    private JLabel pendingOrdersLabel = new JLabel();
    
    // Custom Panels
    private JPanel statsPanel;
    private JPanel revenuePanel;
    private JPanel recentOrdersPanel;
    private JTable ordersTable;

    public admindashboard(int adminId, String name, String email, String contact, String status) {
        this.adminId = adminId;
        this.fullName = name;
        this.email = email;
        this.contact = contact;
        this.status = status;

        initComponents();
        setLocationRelativeTo(null);
        setupCustomTheme();
        setupDashboard();
    }

    public admindashboard(int adminId) {
        this(adminId, "Admin", "N/A", "N/A", "ACTIVE");
    }

    private void setupCustomTheme() {
        // Apply Movie Theater Theme
        getContentPane().setBackground(new Color(15, 15, 25));
        
        // Style sidebar buttons
        JButton[] sideButtons = {jButton2, jButton3, jButton4, jButton5, jButton6};
        for (JButton btn : sideButtons) {
            if (btn != null) {
                btn.setBackground(new Color(220, 20, 60));
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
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
        
        // Style panels
        dashboard.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
        jPanel1.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
        accountprofile.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
    }
    
    private void refreshDashboardData() {
    new Thread(() -> {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                return;
            }
            
            int users = getCount(conn, "SELECT COUNT(*) FROM users WHERE role='user'");
            int products = getCount(conn, "SELECT COUNT(*) FROM products");
            int orders = getCount(conn, "SELECT COUNT(*) FROM orders");
            int pending = getCount(conn, "SELECT COUNT(*) FROM orders WHERE status='Pending'");
            double todayRevenue = getSum(conn, "SELECT SUM(total_price) FROM orders WHERE DATE(order_date) = DATE('now') AND status='Completed'");
            double totalRevenue = getSum(conn, "SELECT SUM(total_price) FROM orders WHERE status='Completed'");
            
            SwingUtilities.invokeLater(() -> {
                if (totalUsersCount != null) totalUsersCount.setText("Users: " + users);
                if (totalProductsCount != null) totalProductsCount.setText("Movies: " + products);
                if (totalOrdersCount != null) totalOrdersCount.setText("Orders: " + orders);
                if (pendingOrdersLabel != null) pendingOrdersLabel.setText("Pending: " + pending);
                if (todayRevenueLabel != null) todayRevenueLabel.setText("Today's Revenue: ₱" + String.format("%,.2f", todayRevenue));
                if (totalRevenueLabel != null) totalRevenueLabel.setText("Total Revenue: ₱" + String.format("%,.2f", totalRevenue));
            });
            
            refreshRecentOrdersTable(conn);
            
        } catch (Exception e) {
            System.out.println("Error refreshing dashboard: " + e.getMessage());
        }
    }).start();
}
    
    private void refreshRecentOrdersTable(Connection conn) {
    try {
        String sql = "SELECT o.id, u.fullname, p.movie_name, o.total_price, o.status, o.order_date " +
                    "FROM orders o " +
                    "JOIN users u ON o.user_id = u.id " +
                    "JOIN products p ON o.product_id = p.id " +
                    "ORDER BY o.order_date DESC LIMIT 10";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();
        
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Order ID", "Customer", "Movie", "Amount", "Status", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("id"),
                rs.getString("fullname"),
                rs.getString("movie_name"),
                "₱" + String.format("%.2f", rs.getDouble("total_price")),
                rs.getString("status"),
                rs.getString("order_date").substring(0, 19)
            });
        }
        
        SwingUtilities.invokeLater(() -> {
            if (ordersTable != null) {
                ordersTable.setModel(model);
                ordersTable.getColumnModel().getColumn(0).setPreferredWidth(70);
                ordersTable.getColumnModel().getColumn(1).setPreferredWidth(140);
                ordersTable.getColumnModel().getColumn(2).setPreferredWidth(180);
                ordersTable.getColumnModel().getColumn(3).setPreferredWidth(90);
                ordersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
                ordersTable.getColumnModel().getColumn(5).setPreferredWidth(150);
            }
        });
        
        rs.close();
        pst.close();
    } catch (Exception e) {
        System.out.println("Error refreshing orders: " + e.getMessage());
    }
}

private void setupDashboard() {
    // Clear existing components properly
    accountprofile.removeAll();
    accountprofile.setLayout(null);
    accountprofile.revalidate();
    accountprofile.repaint();
    
    // Re-create panels fresh
    statsPanel = new JPanel();
    statsPanel.setLayout(null);
    statsPanel.setBackground(new Color(0, 0, 0, 200));
    statsPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 1));
    statsPanel.setBounds(20, 20, 780, 130);
    
    // Welcome Label
    welcomeLabel = new JLabel();
    welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    welcomeLabel.setForeground(new Color(255, 215, 0));
    welcomeLabel.setBounds(20, 15, 500, 35);
    welcomeLabel.setText("Welcome, " + fullName + "!");
    statsPanel.add(welcomeLabel);
    
    // Stats Labels - Create new instances to avoid duplicates
    totalUsersCount = new JLabel();
    totalProductsCount = new JLabel();
    totalOrdersCount = new JLabel();
    pendingOrdersLabel = new JLabel();
    
    Font statsFont = new Font("Segoe UI", Font.BOLD, 14);
    totalUsersCount.setFont(statsFont);
    totalUsersCount.setForeground(Color.WHITE);
    totalUsersCount.setBounds(20, 60, 180, 25);
    statsPanel.add(totalUsersCount);
    
    totalProductsCount.setFont(statsFont);
    totalProductsCount.setForeground(Color.WHITE);
    totalProductsCount.setBounds(220, 60, 180, 25);
    statsPanel.add(totalProductsCount);
    
    totalOrdersCount.setFont(statsFont);
    totalOrdersCount.setForeground(Color.WHITE);
    totalOrdersCount.setBounds(420, 60, 180, 25);
    statsPanel.add(totalOrdersCount);
    
    pendingOrdersLabel.setFont(statsFont);
    pendingOrdersLabel.setForeground(new Color(255, 200, 0));
    pendingOrdersLabel.setBounds(620, 60, 150, 25);
    statsPanel.add(pendingOrdersLabel);
    
    // Revenue Panel - Create new instances
    revenuePanel = new JPanel();
    revenuePanel.setLayout(null);
    revenuePanel.setBackground(new Color(0, 0, 0, 180));
    revenuePanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
    revenuePanel.setBounds(20, 165, 780, 100);
    
    JLabel revenueTitle = new JLabel("REVENUE OVERVIEW", SwingConstants.CENTER);
    revenueTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
    revenueTitle.setForeground(new Color(255, 215, 0));
    revenueTitle.setBounds(0, 10, 780, 25);
    revenuePanel.add(revenueTitle);
    
    todayRevenueLabel = new JLabel();
    totalRevenueLabel = new JLabel();
    
    Font revenueFont = new Font("Segoe UI", Font.BOLD, 16);
    todayRevenueLabel.setFont(revenueFont);
    todayRevenueLabel.setForeground(new Color(0, 255, 100));
    todayRevenueLabel.setHorizontalAlignment(SwingConstants.CENTER);
    todayRevenueLabel.setBounds(0, 45, 380, 35);
    revenuePanel.add(todayRevenueLabel);
    
    totalRevenueLabel.setFont(revenueFont);
    totalRevenueLabel.setForeground(new Color(255, 215, 0));
    totalRevenueLabel.setHorizontalAlignment(SwingConstants.CENTER);
    totalRevenueLabel.setBounds(390, 45, 380, 35);
    revenuePanel.add(totalRevenueLabel);
    
    // Recent Orders Panel
    recentOrdersPanel = new JPanel();
    recentOrdersPanel.setLayout(new BorderLayout());
    recentOrdersPanel.setBackground(new Color(0, 0, 0, 150));
    recentOrdersPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
    recentOrdersPanel.setBounds(20, 280, 780, 200);
    
    JLabel ordersTitle = new JLabel("RECENT ORDERS (Click on Customer to View Details)", SwingConstants.CENTER);
    ordersTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
    ordersTitle.setForeground(new Color(255, 215, 0));
    ordersTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
    recentOrdersPanel.add(ordersTitle, BorderLayout.NORTH);
    
    // Create new table
    String[] columns = {"Order ID", "Customer", "Movie", "Amount", "Status", "Date"};
    ordersTable = new JTable();
    ordersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    ordersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    ordersTable.getTableHeader().setBackground(new Color(220, 20, 60));
    ordersTable.getTableHeader().setForeground(Color.WHITE);
    ordersTable.setRowHeight(28);
    ordersTable.setBackground(new Color(40, 40, 50));
    ordersTable.setForeground(Color.WHITE);
    ordersTable.setSelectionBackground(new Color(255, 69, 0));
    ordersTable.setSelectionForeground(Color.WHITE);
    
    // Add mouse listener
    ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int row = ordersTable.getSelectedRow();
            if (row >= 0) {
                try {
                    int userId = getUserIdFromOrder(ordersTable.getValueAt(row, 0).toString());
                    String customerName = ordersTable.getValueAt(row, 1).toString();
                    showUserDetailsDialog(userId, customerName);
                } catch (Exception ex) {
                    // Handle error silently
                }
            }
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(ordersTable);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    recentOrdersPanel.add(scrollPane, BorderLayout.CENTER);
    
    accountprofile.add(statsPanel);
    accountprofile.add(revenuePanel);
    accountprofile.add(recentOrdersPanel);
    
    jLabel2.setVisible(false);
    
    accountprofile.revalidate();
    accountprofile.repaint();
    
    // Load all dashboard data
    loadAllDashboardData();
}

    private void loadAllDashboardData() {
        new Thread(() -> {
            try (Connection conn = config.connectDB()) {
                if (conn == null) {
                    System.out.println("Database connection failed!");
                    return;
                }
                
                // Get all counts
                int users = getCount(conn, "SELECT COUNT(*) FROM users WHERE role='user'");
                int products = getCount(conn, "SELECT COUNT(*) FROM products");
                int orders = getCount(conn, "SELECT COUNT(*) FROM orders");
                int pending = getCount(conn, "SELECT COUNT(*) FROM orders WHERE status='Pending'");
                double todayRevenue = getSum(conn, "SELECT SUM(total_price) FROM orders WHERE DATE(order_date) = DATE('now') AND status='Completed'");
                double totalRevenue = getSum(conn, "SELECT SUM(total_price) FROM orders WHERE status='Completed'");
                
                SwingUtilities.invokeLater(() -> {
                    totalUsersCount.setText("Users: " + users);
                    totalProductsCount.setText("Movies: " + products);
                    totalOrdersCount.setText("Orders: " + orders);
                    pendingOrdersLabel.setText("Pending: " + pending);
                    todayRevenueLabel.setText("Today's Revenue: ₱" + String.format("%,.2f", todayRevenue));
                    totalRevenueLabel.setText("Total Revenue: ₱" + String.format("%,.2f", totalRevenue));
                });
                
                // Load recent orders
                loadRecentOrders(conn);
                
            } catch (Exception e) {
                System.out.println("Error loading dashboard: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
    
    private int getCount(Connection conn, String sql) {
        try (PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error getting count: " + e.getMessage());
        }
        return 0;
    }
    
    private double getSum(Connection conn, String sql) {
        try (PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Error getting sum: " + e.getMessage());
        }
        return 0;
    }
    
    private void loadRecentOrders(Connection conn) {
        try {
            String sql = "SELECT o.id, u.fullname, p.movie_name, o.total_price, o.status, o.order_date " +
                        "FROM orders o " +
                        "JOIN users u ON o.user_id = u.id " +
                        "JOIN products p ON o.product_id = p.id " +
                        "ORDER BY o.order_date DESC LIMIT 10";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Order ID", "Customer", "Movie", "Amount", "Status", "Date"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            while (rs.next()) {
                String status = rs.getString("status");
                String statusDisplay = status;
                
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("fullname"),
                    rs.getString("movie_name"),
                    "₱" + String.format("%.2f", rs.getDouble("total_price")),
                    statusDisplay,
                    rs.getString("order_date").substring(0, 19)
                });
            }
            
            SwingUtilities.invokeLater(() -> {
                ordersTable.setModel(model);
                // Set column widths
                ordersTable.getColumnModel().getColumn(0).setPreferredWidth(70);
                ordersTable.getColumnModel().getColumn(1).setPreferredWidth(140);
                ordersTable.getColumnModel().getColumn(2).setPreferredWidth(180);
                ordersTable.getColumnModel().getColumn(3).setPreferredWidth(90);
                ordersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
                ordersTable.getColumnModel().getColumn(5).setPreferredWidth(150);
            });
            
            rs.close();
            pst.close();
        } catch (Exception e) {
            System.out.println("Error loading recent orders: " + e.getMessage());
        }
    }
    
    private int getUserIdFromOrder(String orderId) {
        try (Connection conn = config.connectDB()) {
            String sql = "SELECT user_id FROM orders WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, Integer.parseInt(orderId));
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    private void showUserDetailsDialog(int userId, String userName) {
        JDialog dialog = new JDialog(this, "USER DETAILS & ORDERS - " + userName, true);
        dialog.setSize(950, 750);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(new Color(20, 20, 35));
        
        JLabel titleLabel = new JLabel("USER INFORMATION & ORDER MANAGEMENT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBounds(0, 20, 950, 40);
        dialog.add(titleLabel);
        
        try {
            Connection con = config.connectDB();
            
            // Get user information
            String userSql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement userPst = con.prepareStatement(userSql);
            userPst.setInt(1, userId);
            ResultSet userRs = userPst.executeQuery();
            
            if (userRs.next()) {
                // User Info Panel
                JPanel infoPanel = new JPanel();
                infoPanel.setLayout(null);
                infoPanel.setBackground(new Color(30, 30, 45));
                infoPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
                infoPanel.setBounds(20, 80, 910, 160);
                dialog.add(infoPanel);
                
                JLabel infoTitle = new JLabel("USER PROFILE", SwingConstants.CENTER);
                infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
                infoTitle.setForeground(new Color(255, 215, 0));
                infoTitle.setBounds(0, 5, 910, 30);
                infoPanel.add(infoTitle);
                
                Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
                Font valueFont = new Font("Segoe UI", Font.PLAIN, 14);
                
                // Full Name
                JLabel nameLabel = new JLabel("Full Name:");
                nameLabel.setFont(labelFont);
                nameLabel.setForeground(new Color(255, 215, 0));
                nameLabel.setBounds(30, 50, 120, 25);
                infoPanel.add(nameLabel);
                
                JLabel nameValue = new JLabel(userRs.getString("fullname"));
                nameValue.setFont(valueFont);
                nameValue.setForeground(Color.WHITE);
                nameValue.setBounds(160, 50, 350, 25);
                infoPanel.add(nameValue);
                
                // Email
                JLabel emailLabel = new JLabel("Email:");
                emailLabel.setFont(labelFont);
                emailLabel.setForeground(new Color(255, 215, 0));
                emailLabel.setBounds(30, 85, 120, 25);
                infoPanel.add(emailLabel);
                
                JLabel emailValue = new JLabel(userRs.getString("email"));
                emailValue.setFont(valueFont);
                emailValue.setForeground(Color.WHITE);
                emailValue.setBounds(160, 85, 350, 25);
                infoPanel.add(emailValue);
                
                // Contact
                JLabel contactLabel = new JLabel("Contact:");
                contactLabel.setFont(labelFont);
                contactLabel.setForeground(new Color(255, 215, 0));
                contactLabel.setBounds(30, 120, 120, 25);
                infoPanel.add(contactLabel);
                
                String contactText = userRs.getString("contact");
                if (contactText == null) contactText = "N/A";
                JLabel contactValue = new JLabel(contactText);
                contactValue.setFont(valueFont);
                contactValue.setForeground(Color.WHITE);
                contactValue.setBounds(160, 120, 250, 25);
                infoPanel.add(contactValue);
                
                // Status
                JLabel statusLabel = new JLabel("Status:");
                statusLabel.setFont(labelFont);
                statusLabel.setForeground(new Color(255, 215, 0));
                statusLabel.setBounds(500, 50, 80, 25);
                infoPanel.add(statusLabel);
                
                String userStatus = userRs.getString("status");
                JLabel statusValue = new JLabel(userStatus);
                statusValue.setFont(valueFont);
                statusValue.setForeground(userStatus.equals("Active") ? new Color(0, 255, 0) : Color.RED);
                statusValue.setBounds(590, 50, 150, 25);
                infoPanel.add(statusValue);
                
                // Role
                JLabel roleLabel = new JLabel("Role:");
                roleLabel.setFont(labelFont);
                roleLabel.setForeground(new Color(255, 215, 0));
                roleLabel.setBounds(500, 85, 80, 25);
                infoPanel.add(roleLabel);
                
                JLabel roleValue = new JLabel(userRs.getString("role"));
                roleValue.setFont(valueFont);
                roleValue.setForeground(new Color(255, 200, 0));
                roleValue.setBounds(590, 85, 150, 25);
                infoPanel.add(roleValue);
                
                // Member Since
                JLabel sinceLabel = new JLabel("Member Since:");
                sinceLabel.setFont(labelFont);
                sinceLabel.setForeground(new Color(255, 215, 0));
                sinceLabel.setBounds(500, 120, 120, 25);
                infoPanel.add(sinceLabel);
                
                String createdAt = userRs.getString("created_at");
                String sinceText = (createdAt != null && createdAt.length() >= 10) ? createdAt.substring(0, 10) : "N/A";
                JLabel sinceValue = new JLabel(sinceText);
                sinceValue.setFont(valueFont);
                sinceValue.setForeground(Color.WHITE);
                sinceValue.setBounds(630, 120, 200, 25);
                infoPanel.add(sinceValue);
            }
            userRs.close();
            userPst.close();
            
            // Orders Panel
            JPanel ordersPanel = new JPanel();
            ordersPanel.setLayout(new BorderLayout());
            ordersPanel.setBackground(new Color(30, 30, 45));
            ordersPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
            ordersPanel.setBounds(20, 260, 910, 350);
            dialog.add(ordersPanel);
            
            JLabel ordersTitle = new JLabel("USER ORDERS", SwingConstants.CENTER);
            ordersTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
            ordersTitle.setForeground(new Color(255, 215, 0));
            ordersTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            ordersPanel.add(ordersTitle, BorderLayout.NORTH);
            
            // Get user orders
            String orderSql = "SELECT o.id, p.movie_name, o.quantity, o.total_price, o.order_date, o.status, o.payment_method " +
                             "FROM orders o JOIN products p ON o.product_id = p.id " +
                             "WHERE o.user_id = ? ORDER BY o.order_date DESC";
            PreparedStatement orderPst = con.prepareStatement(orderSql);
            orderPst.setInt(1, userId);
            ResultSet orderRs = orderPst.executeQuery();
            
            String[] orderColumns = {"Order ID", "Movie", "Qty", "Total Price", "Order Date", "Status", "Payment", "Action"};
            DefaultTableModel orderModel = new DefaultTableModel(orderColumns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 7;
                }
            };
            
            while (orderRs.next()) {
                String status = orderRs.getString("status");
                String paymentMethod = orderRs.getString("payment_method");
                if (paymentMethod == null) paymentMethod = "Cash";
                
                orderModel.addRow(new Object[]{
                    orderRs.getInt("id"),
                    orderRs.getString("movie_name"),
                    orderRs.getInt("quantity"),
                    "₱" + String.format("%.2f", orderRs.getDouble("total_price")),
                    orderRs.getString("order_date"),
                    status,
                    paymentMethod,
                    status.equals("Pending") ? "Authorize" : "Completed"
                });
            }
            
            JTable userOrdersTable = new JTable(orderModel);
            userOrdersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            userOrdersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            userOrdersTable.getTableHeader().setBackground(new Color(220, 20, 60));
            userOrdersTable.getTableHeader().setForeground(Color.WHITE);
            userOrdersTable.setRowHeight(30);
            userOrdersTable.setBackground(new Color(40, 40, 50));
            userOrdersTable.setForeground(Color.WHITE);
            userOrdersTable.setSelectionBackground(new Color(255, 69, 0));
            
            // Add button editor for Authorize
            userOrdersTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
            userOrdersTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), userOrdersTable, orderModel, userId, dialog));
            
            JScrollPane scrollPane = new JScrollPane(userOrdersTable);
            ordersPanel.add(scrollPane, BorderLayout.CENTER);
            
            orderRs.close();
            orderPst.close();
            
            // Close button
            JButton closeBtn = new JButton("CLOSE");
            closeBtn.setBounds(400, 630, 150, 45);
            closeBtn.setBackground(new Color(100, 100, 100));
            closeBtn.setForeground(Color.WHITE);
            closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeBtn.addActionListener(e -> dialog.dispose());
            dialog.add(closeBtn);
            
            con.close();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, "Error loading user details: " + e.getMessage());
        }
        
        dialog.setVisible(true);
    }
    
    // Button Renderer Class
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(220, 20, 60));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    // Button Editor Class
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private JTable table;
        private DefaultTableModel model;
        private int userId;
        private JDialog parentDialog;
        
        public ButtonEditor(JCheckBox checkBox, JTable table, DefaultTableModel model, int userId, JDialog parentDialog) {
            super(checkBox);
            this.table = table;
            this.model = model;
            this.userId = userId;
            this.parentDialog = parentDialog;
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(220, 20, 60));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 11));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = table.getSelectedRow();
                int orderId = (int) model.getValueAt(row, 0);
                
                int confirm = JOptionPane.showConfirmDialog(parentDialog,
                    "Authorize payment for Order #" + orderId + "?\n\nThis will mark the order as COMPLETED.",
                    "Authorize Payment", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        Connection con = config.connectDB();
                        String sql = "UPDATE orders SET status = 'Completed' WHERE id = ?";
                        PreparedStatement pst = con.prepareStatement(sql);
                        pst.setInt(1, orderId);
                        pst.executeUpdate();
                        pst.close();
                        con.close();
                        
                        JOptionPane.showMessageDialog(parentDialog, "Payment authorized successfully!\nOrder #" + orderId + " is now COMPLETED.");
                        
                        parentDialog.dispose();
                        showUserDetailsDialog(userId, "");
                        
                        // Refresh main dashboard
                        loadAllDashboardData();
                        
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(parentDialog, "Error: " + ex.getMessage());
                    }
                }
            }
            isPushed = false;
            return label;
        }
        
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    // ================= GENERATED BUTTON ACTIONS =================
    private void accountprofileMouseClicked(java.awt.event.MouseEvent evt) {
        refreshDashboardData();
        repaint();
    }

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {
    refreshDashboardData();
        repaint();
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        new Profile(adminId, fullName, email, contact, status).setVisible(true);
        dispose();
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        new products(adminId).setVisible(true);
        dispose();
    }

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {
        new Orders(adminId).setVisible(true);
        dispose();
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new USERS.login().setVisible(true);
            dispose();
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        landing = new javax.swing.JPanel();
        content = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        logoo = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        dashboard = new javax.swing.JPanel();
        accountprofile = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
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

        jButton4.setBackground(new java.awt.Color(255, 255, 255));
        jButton4.setText("Home");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, 100, 40));

        jButton5.setBackground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Products");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 230, 100, 40));

        jButton6.setBackground(new java.awt.Color(255, 255, 255));
        jButton6.setText("Orders");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 310, 100, 40));

        jButton3.setBackground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Logout");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 410, 120, 30));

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
        accountprofile.setLayout(null);

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 215, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Laugh loud, cry harder, feel the loved and enjoy the ride");
        jLabel2.setPreferredSize(new java.awt.Dimension(450, 50));
        accountprofile.add(jLabel2);
        jLabel2.setBounds(50, 400, 590, 50);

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
    
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        java.awt.EventQueue.invokeLater(() -> {
            new admindashboard(1, "Admin User", "admin@cinema.com", "09123456789", "ACTIVE").setVisible(true);
        });
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel accountprofile;
    private javax.swing.JLabel background;
    private javax.swing.JPanel content;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel header;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel landing;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel logoo;
    // End of variables declaration//GEN-END:variables
}