package ADMINN;

import USERS.login;
import USERS.userdashboard;
import config.config;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import java.awt.Cursor;
import javax.swing.BorderFactory;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Profile extends javax.swing.JFrame {

    private int adminId;
    private String fullName, email, contact, status;
    private boolean isUserView = false;


    // NEW CONSTRUCTOR (WITH DATA FROM LOGIN)
// CONSTRUCTOR FOR ADMIN
// CONSTRUCTOR FOR ADMIN
public Profile(int id, String name, String email, String contact, String status) {
    this.adminId = id;
    this.fullName = name;
    this.email = email;
    this.contact = contact;
    this.status = status;
    this.isUserView = false;

    initComponents();
    setLocationRelativeTo(null);
    applyCinemaTheme();

    lblAccountId.setText("ACCOUNT ID : " + id);
    lblFullName.setText("FULL NAME : " + name);
    lblEmail.setText("EMAIL : " + email);
    lblContact.setText("CONTACT NO. : " + contact);
    lblStatus.setText("USER STATUS : " + status);
    lblName.setText("ADMIN DASHBOARD");  // FIXED: For admin

    accountprofile.setVisible(true);
    
    jButton11.addActionListener(e -> showEditProfileDialog());
}

// CONSTRUCTOR FOR USER
// CONSTRUCTOR FOR USER
public Profile(int id, String name, String email, String contact, String status, boolean isUser) {
    this.adminId = id;
    this.fullName = name;
    this.email = email;
    this.contact = contact;
    this.status = status;
    this.isUserView = isUser;

    initComponents();
    setLocationRelativeTo(null);
    applyCinemaTheme();

    lblAccountId.setText("ACCOUNT ID : " + id);
    lblFullName.setText("FULL NAME : " + name);
    lblEmail.setText("EMAIL : " + email);
    lblContact.setText("CONTACT NO. : " + contact);
    lblStatus.setText("USER STATUS : " + status);
    lblName.setText("WELCOME, " + name.toUpperCase());  // FIXED: For user

    accountprofile.setVisible(true);
    
    jButton11.addActionListener(e -> showEditProfileDialog());
}

    // OPTIONAL (for testing only)

private void refreshProfile() {
    lblAccountId.setText("ACCOUNT ID : " + adminId);
    lblFullName.setText("FULL NAME : " + fullName);
    lblEmail.setText("EMAIL : " + email);
    lblContact.setText("CONTACT NO. : " + contact);
    lblStatus.setText("USER STATUS : " + status);
    
    // FIXED: Show correct welcome message based on role
    if (isUserView) {
        lblName.setText("WELCOME, " + fullName.toUpperCase());
    } else {
        lblName.setText("ADMIN DASHBOARD");
    }
}

    public Profile() {
        initComponents();
        accountprofile.setVisible(false);
        applyCinemaTheme();
    }

    private void applyCinemaTheme() {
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
        
        // Style edit button
        if (jButton11 != null) {
            jButton11.setBackground(new Color(220, 20, 60));
            jButton11.setForeground(Color.WHITE);
            jButton11.setFont(new Font("Segoe UI", Font.BOLD, 16));
            jButton11.setFocusPainted(false);
            jButton11.setCursor(new Cursor(Cursor.HAND_CURSOR));
            jButton11.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            
            jButton11.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    jButton11.setBackground(new Color(255, 69, 0));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    jButton11.setBackground(new Color(220, 20, 60));
                }
            });
        }
        
        // Style panels
        dashboard.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
        jPanel1.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
        accountprofile.setBorder(BorderFactory.createLineBorder(new Color(255, 140, 0), 2));
        
        // Style labels
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblName.setForeground(new Color(255, 215, 0));
        
        JLabel[] infoLabels = {lblAccountId, lblFullName, lblEmail, lblContact, lblStatus};
        for (JLabel label : infoLabels) {
            if (label != null) {
                label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
                label.setForeground(Color.WHITE);
            }
        }
    }
    
    private void showEditProfileDialog() {
        JDialog dialog = new JDialog(this, "EDIT PROFILE", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(new Color(20, 20, 35));
        
        JLabel titleLabel = new JLabel("EDIT YOUR INFORMATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBounds(0, 20, 500, 40);
        dialog.add(titleLabel);
        
        // Full Name (Non-editable - display only)
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(new Color(255, 215, 0));
        nameLabel.setBounds(50, 80, 150, 25);
        dialog.add(nameLabel);
        
        JTextField nameField = new JTextField(fullName);
        nameField.setBounds(50, 110, 400, 40);
        nameField.setEditable(false);
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dialog.add(nameField);
        
        // Email (Editable)
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(new Color(255, 215, 0));
        emailLabel.setBounds(50, 165, 150, 25);
        dialog.add(emailLabel);
        
        JTextField emailField = new JTextField(email);
        emailField.setBounds(50, 195, 400, 40);
        emailField.setBackground(new Color(50, 50, 50));
        emailField.setForeground(Color.WHITE);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dialog.add(emailField);
        
        // Contact (Editable)
        JLabel contactLabel = new JLabel("Contact Number:");
        contactLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        contactLabel.setForeground(new Color(255, 215, 0));
        contactLabel.setBounds(50, 250, 150, 25);
        dialog.add(contactLabel);
        
        JTextField contactField = new JTextField(contact);
        contactField.setBounds(50, 280, 400, 40);
        contactField.setBackground(new Color(50, 50, 50));
        contactField.setForeground(Color.WHITE);
        contactField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dialog.add(contactField);
        
        // Buttons
        JButton saveBtn = new JButton("SAVE CHANGES");
        saveBtn.setBounds(100, 350, 130, 40);
        saveBtn.setBackground(new Color(220, 20, 60));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dialog.add(saveBtn);
        
        JButton cancelBtn = new JButton("CANCEL");
        cancelBtn.setBounds(270, 350, 130, 40);
        cancelBtn.setBackground(new Color(100, 100, 100));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dialog.add(cancelBtn);
        
        saveBtn.addActionListener(e -> {
            String newEmail = emailField.getText().trim();
            String newContact = contactField.getText().trim();
            
            if (newEmail.isEmpty() || newContact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields!");
                return;
            }
            
            try {
                Connection con = config.connectDB();
                String sql = "UPDATE users SET email = ?, contact = ? WHERE id = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, newEmail);
                pst.setString(2, newContact);
                pst.setInt(3, adminId);
                
                int updated = pst.executeUpdate();
                pst.close();
                con.close();
                
                if (updated > 0) {
                    this.email = newEmail;
                    this.contact = newContact;
                    
                    // Update display labels
                    lblEmail.setText("EMAIL : " + newEmail);
                    lblContact.setText("CONTACT NO. : " + newContact);
                    
                    JOptionPane.showMessageDialog(dialog, "Profile updated successfully!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update profile!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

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
        jButton6 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        dashboard = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        accountprofile = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        lblAccountId = new javax.swing.JLabel();
        lblFullName = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblContact = new javax.swing.JLabel();
        jButton11 = new javax.swing.JButton();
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

        lblName.setFont(new java.awt.Font("Tahoma", 3, 24)); // NOI18N
        lblName.setForeground(new java.awt.Color(255, 255, 255));
        lblName.setText("WELCOME, ADMIN");
        dashboard.add(lblName, new org.netbeans.lib.awtextra.AbsoluteConstraints(38, 13, 400, 60));

        accountprofile.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(250, 140, 0), 2));
        accountprofile.setOpaque(false);
        accountprofile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                accountprofileMouseClicked(evt);
            }
        });
        accountprofile.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatus.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(255, 255, 255));
        lblStatus.setText("USER STATUS : ");
        accountprofile.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 320, 650, 50));

        lblAccountId.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblAccountId.setForeground(new java.awt.Color(255, 255, 255));
        lblAccountId.setText("ACCOUNT ID : ");
        accountprofile.add(lblAccountId, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, 500, 60));

        lblFullName.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblFullName.setForeground(new java.awt.Color(255, 255, 255));
        lblFullName.setText("FULL NAME : ");
        accountprofile.add(lblFullName, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 140, 520, 40));

        lblEmail.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(255, 255, 255));
        lblEmail.setText("EMAIL : ");
        accountprofile.add(lblEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 200, 650, 50));

        lblContact.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblContact.setForeground(new java.awt.Color(255, 255, 255));
        lblContact.setText("CONTACT NO. :");
        accountprofile.add(lblContact, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 260, 640, 40));

        jButton11.setText("EDIT PROFILE");
        accountprofile.add(jButton11, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 420, -1, 60));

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

    private void accountprofileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_accountprofileMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_accountprofileMouseClicked

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
    refreshProfile();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
    if (isUserView) {
        new Orders(adminId, true).setVisible(true);
    } else {
        new Orders(adminId).setVisible(true);
    }
    dispose();
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        int confirm = JOptionPane.showConfirmDialog(
            null,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            new login().setVisible(true); // balik sa login
            dispose(); // close current window
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
    if (isUserView) {
        new userdashboard(adminId, fullName, email, contact, status).setVisible(true);
    } else {
        new admindashboard(adminId, fullName, email, contact, status).setVisible(true);
    }
    dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
    if (isUserView) {
        new products(adminId, true).setVisible(true);
    } else {
        new products(adminId).setVisible(true);
    }
    dispose();
    }//GEN-LAST:event_jButton5ActionPerformed

    /**
     * @param args the command line arguments
     */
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

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Profile().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel accountprofile;
    private javax.swing.JLabel background;
    private javax.swing.JPanel content;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel header;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel landing;
    private javax.swing.JLabel lblAccountId;
    private javax.swing.JLabel lblContact;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel logoo;
    // End of variables declaration//GEN-END:variables
}
