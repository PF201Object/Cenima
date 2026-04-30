package USERS;

import ADMINN.Orders;
import ADMINN.products;
import ADMINN.Profile;
import config.config;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class userdashboard extends javax.swing.JFrame {

    private int adminId;
    private final String fullName;
    private final String email;
    private final String contact;
    private final String status;

    // Dashboard stats labels
    private JLabel welcomeLabel = new JLabel();
    private JLabel totalUsersCount = new JLabel();
    private JLabel totalProductsCount = new JLabel();
    private JLabel totalOrdersCount = new JLabel();
    
    // Custom styled panels
    private JPanel statsPanel;
    private JPanel featuredPanel;

    public userdashboard(int adminId, String name, String email, String contact, String status) {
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

    public userdashboard(int adminId) {
        this(adminId, "User", "N/A", "N/A", "ACTIVE");
    }

    private void setupCustomTheme() {
        // Apply Movie Theater Theme to the frame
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
                
                // Hover effect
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

    private void setupDashboard() {
        // Clear existing components
        accountprofile.removeAll();
        accountprofile.setLayout(null);
        
        // Create stats panel with movie theme
        statsPanel = new JPanel();
        statsPanel.setLayout(null);
        statsPanel.setBackground(new Color(0, 0, 0, 180));
        statsPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 1));
        statsPanel.setBounds(20, 20, 780, 120);
        
        // Welcome label styling
        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(255, 215, 0));
        welcomeLabel.setBounds(20, 15, 500, 35);
        welcomeLabel.setText("Welcome, " + fullName + "!");
        statsPanel.add(welcomeLabel);
        
        // Stats labels styling
        Font statsFont = new Font("Segoe UI", Font.BOLD, 14);
        Color statsColor = new Color(255, 255, 255);
        
        totalUsersCount = new JLabel();
        totalUsersCount.setFont(statsFont);
        totalUsersCount.setForeground(statsColor);
        totalUsersCount.setBounds(20, 60, 200, 25);
        statsPanel.add(totalUsersCount);
        
        totalProductsCount = new JLabel();
        totalProductsCount.setFont(statsFont);
        totalProductsCount.setForeground(statsColor);
        totalProductsCount.setBounds(250, 60, 200, 25);
        statsPanel.add(totalProductsCount);
        
        totalOrdersCount = new JLabel();
        totalOrdersCount.setFont(statsFont);
        totalOrdersCount.setForeground(statsColor);
        totalOrdersCount.setBounds(500, 60, 200, 25);
        statsPanel.add(totalOrdersCount);
        
        // Featured movie section
        featuredPanel = new JPanel();
        featuredPanel.setLayout(null);
        featuredPanel.setBackground(new Color(0, 0, 0, 150));
        featuredPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
        featuredPanel.setBounds(20, 160, 780, 300);
        
        JLabel featuredTitle = new JLabel("NOW SHOWING", SwingConstants.CENTER);
        featuredTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        featuredTitle.setForeground(new Color(255, 215, 0));
        featuredTitle.setBounds(0, 15, 780, 30);
        featuredPanel.add(featuredTitle);
        
        // Add movie cards
        addMovieCards();
        
        accountprofile.add(statsPanel);
        accountprofile.add(featuredPanel);
        
        // Hide old label
        jLabel2.setVisible(false);
        
        accountprofile.revalidate();
        accountprofile.repaint();
        
        loadDashboardCounts();
    }
    
    private void addMovieCards() {
        String[][] movies = {
            {"The Batman", "Now Showing", "400"},
            {"Oppenheimer", "Now Showing", "420"},
            {"Barbie", "Now Showing", "350"},
            {"Spider-Verse", "Coming Soon", "390"}
        };
        
        int xPos = 30;
        for (int i = 0; i < movies.length; i++) {
            JPanel card = createMovieCard(movies[i][0], movies[i][1], movies[i][2]);
            card.setBounds(xPos, 60, 170, 200);
            featuredPanel.add(card);
            xPos += 190;
        }
    }
    
    private JPanel createMovieCard(String title, String status, String price) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(new Color(30, 30, 40));
        card.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 1));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(0, 50, 170, 30);
        card.add(titleLabel);
        
        JLabel statusLabel = new JLabel(status);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(status.equals("Now Showing") ? new Color(0, 255, 0) : new Color(255, 200, 0));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBounds(0, 90, 170, 20);
        card.add(statusLabel);
        
        JLabel priceLabel = new JLabel("₱" + price);
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priceLabel.setForeground(new Color(255, 215, 0));
        priceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        priceLabel.setBounds(0, 120, 170, 20);
        card.add(priceLabel);
        
        JButton bookBtn = new JButton("BOOK NOW");
        bookBtn.setBackground(new Color(220, 20, 60));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        bookBtn.setBorderPainted(false);
        bookBtn.setFocusPainted(false);
        bookBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bookBtn.setBounds(35, 155, 100, 25);
        bookBtn.addActionListener(e -> {
            new products(adminId, true).setVisible(true);
            dispose();
        });
        card.add(bookBtn);
        
        return card;
    }

    private void loadDashboardCounts() {
        new Thread(() -> {
            try (Connection conn = config.connectDB()) {
                if (conn == null) {
                    System.out.println("Database connection failed!");
                    return;
                }
                
                int users = getCount(conn, "SELECT COUNT(*) FROM users WHERE role='user'");
                int products = getCount(conn, "SELECT COUNT(*) FROM products");
                int orders = getCount(conn, "SELECT COUNT(*) FROM orders WHERE user_id=" + adminId);
                
                SwingUtilities.invokeLater(() -> {
                    totalUsersCount.setText("Users: " + users);
                    totalProductsCount.setText("Movies: " + products);
                    totalOrdersCount.setText("Orders: " + orders);
                });
            } catch (Exception e) {
                System.out.println("Error loading dashboard: " + e.getMessage());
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

    // ================= GENERATED BUTTON ACTIONS =================
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
    new Profile(adminId, fullName, email, contact, status, true).setVisible(true);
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
        // Home button - refresh to current user dashboard
        setupDashboard();
        repaint();
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        new products(adminId, true).setVisible(true);
        dispose();
    }

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {
        new Orders(adminId, true).setVisible(true);
        dispose();
    }

    private void accountprofileMouseClicked(java.awt.event.MouseEvent evt) {
        setupDashboard();
        repaint();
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
        jButton2 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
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

        jButton2.setBackground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Profile");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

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
            new userdashboard(1, "Test User", "test@email.com", "09123456789", "ACTIVE").setVisible(true);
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