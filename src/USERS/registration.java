package USERS;


import USERS.login;
import config.config;
import java.awt.Color;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class registration extends javax.swing.JFrame {
        
    
    config con = new config();

    public registration() {
     initComponents();
     
     // Role Combo Box
roleCombo = new JComboBox<>();
roleCombo.addItem("User");
roleCombo.addItem("Admin");
content.add(roleCombo);
roleCombo.setBounds(400, 440, 230, 40); // adjust position

// Admin Passkey Field (hidden by default)
adminPasskey = new JTextField();
adminPasskey.setEnabled(false); // disabled until Admin is selected
content.add(adminPasskey);
adminPasskey.setBounds(400, 490, 230, 40);

// Optional: show label
JLabel roleLabel = new JLabel("ROLE:");
roleLabel.setForeground(Color.WHITE);
content.add(roleLabel);
roleLabel.setBounds(330, 440, 60, 40);

JLabel passLabel = new JLabel("ADMIN PASSKEY:");
passLabel.setForeground(Color.WHITE);
content.add(passLabel);
passLabel.setBounds(270, 490, 130, 40);

    roleCombo.addActionListener(new java.awt.event.ActionListener() {
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        String selectedRole = (String) roleCombo.getSelectedItem();
        if (selectedRole.equals("Admin")) {
            adminPasskey.setEnabled(true);
        } else {
            adminPasskey.setText("");
            adminPasskey.setEnabled(false);
        }
    }
});
 
  }
    
    

private javax.swing.JComboBox<String> roleCombo;
private javax.swing.JTextField adminPasskey; // para sa admin passkey

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        landing = new javax.swing.JPanel();
        content = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        logoo = new javax.swing.JLabel();
        registerbtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cn = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        fname = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        em = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        pswrd = new javax.swing.JPasswordField();
        backbtn = new javax.swing.JButton();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximizedBounds(new java.awt.Rectangle(0, 0, 1000, 600));
        setMinimumSize(new java.awt.Dimension(1000, 600));
        setResizable(false);
        getContentPane().setLayout(null);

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

        registerbtn.setBackground(new java.awt.Color(220, 20, 60));
        registerbtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        registerbtn.setForeground(new java.awt.Color(255, 255, 255));
        registerbtn.setText("REGISTER ");
        registerbtn.setBorderPainted(false);
        registerbtn.setFocusPainted(false);
        registerbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerbtnActionPerformed(evt);
            }
        });
        content.add(registerbtn);
        registerbtn.setBounds(420, 480, 130, 33);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(250, 50, 50));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("WELCOME");
        content.add(jLabel1);
        jLabel1.setBounds(420, 90, 150, 50);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(200, 200, 200));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Don't have an account yet sign up!");
        content.add(jLabel2);
        jLabel2.setBounds(370, 140, 260, 20);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("EMAIL: ");
        content.add(jLabel3);
        jLabel3.setBounds(330, 280, 90, 20);

        cn.setBackground(new java.awt.Color(245, 245, 245));
        cn.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cn.setForeground(new java.awt.Color(30, 30, 30));
        cn.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        content.add(cn);
        cn.setBounds(400, 330, 230, 40);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("FULL NAME : ");
        content.add(jLabel4);
        jLabel4.setBounds(290, 220, 90, 20);

        fname.setBackground(new java.awt.Color(245, 245, 245));
        fname.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        fname.setForeground(new java.awt.Color(30, 30, 30));
        fname.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        fname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fnameActionPerformed(evt);
            }
        });
        content.add(fname);
        fname.setBounds(400, 210, 230, 40);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("PASSWORD :");
        content.add(jLabel6);
        jLabel6.setBounds(290, 400, 100, 14);

        em.setBackground(new java.awt.Color(245, 245, 245));
        em.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        em.setForeground(new java.awt.Color(30, 30, 30));
        em.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        content.add(em);
        em.setBounds(400, 270, 230, 40);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("CONTACT NO. :");
        content.add(jLabel7);
        jLabel7.setBounds(270, 340, 120, 20);

        pswrd.setBackground(new java.awt.Color(245, 245, 245));
        pswrd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pswrd.setForeground(new java.awt.Color(30, 30, 30));
        pswrd.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        content.add(pswrd);
        pswrd.setBounds(400, 390, 230, 40);

        backbtn.setBackground(new java.awt.Color(220, 20, 60));
        backbtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        backbtn.setForeground(new java.awt.Color(255, 255, 255));
        backbtn.setText("BACK");
        backbtn.setBorderPainted(false);
        backbtn.setFocusPainted(false);
        backbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backbtnActionPerformed(evt);
            }
        });
        content.add(backbtn);
        backbtn.setBounds(600, 480, 130, 33);

        background.setFont(new java.awt.Font("Tahoma", 2, 20)); // NOI18N
        background.setForeground(new java.awt.Color(255, 140, 0));
        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/qe.jpg"))); // NOI18N
        background.setToolTipText("");
        background.setMaximumSize(new java.awt.Dimension(1000, 600));
        background.setPreferredSize(new java.awt.Dimension(1000, 600));
        content.add(background);
        background.setBounds(0, 0, 1000, 600);

        landing.add(content);
        content.setBounds(0, 0, 1000, 600);

        getContentPane().add(landing);
        landing.setBounds(0, 0, 1000, 600);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void fnameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fnameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fnameActionPerformed

    private void backbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backbtnActionPerformed

            this.dispose(); // close current window
            new login().setVisible(true);
    }//GEN-LAST:event_backbtnActionPerformed

    private void registerbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerbtnActionPerformed

    String fullname = fname.getText().trim();
    String email = em.getText().trim();
    String contact = cn.getText().trim();
    String password = new String(pswrd.getPassword()).trim();
    String role = (String) roleCombo.getSelectedItem();

    // Check empty fields
    if(fullname.isEmpty() || email.isEmpty() || contact.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "All fields are required!");
        return;
    }

    // If Admin, check passkey
    if (role.equals("Admin")) {
        String passkey = adminPasskey.getText().trim();
        if (!passkey.equals("12345")) {
            JOptionPane.showMessageDialog(this, "Invalid Admin Passkey!");
            return; // stop registration
        }
    }

    // Basic email validation
    if(!email.matches("^\\S+@\\S+\\.\\S+$")) {
        JOptionPane.showMessageDialog(this, "Invalid email format!");
        return;
    }

    try {
        java.sql.Connection conn = con.connectDB();
        java.sql.PreparedStatement pst = conn.prepareStatement(
            "SELECT * FROM users WHERE email = ? OR contact = ?"
        );
        pst.setString(1, email);
        pst.setString(2, contact);
        java.sql.ResultSet rs = pst.executeQuery();

        if(rs.next()) {
            JOptionPane.showMessageDialog(this, "Email or Contact already exists");
        } else {
            rs.close();
            pst.close();

            // Insert user with role
            String insertQuery = "INSERT INTO users(fullname, email, contact, password, role, status) VALUES (?, ?, ?, ?, ?, ?)";
            con.addRecord(insertQuery, fullname, email, contact, password, role,  "active");

            JOptionPane.showMessageDialog(this, "Registration Successful!");

            // Clear all fields
            fname.setText("");
            em.setText("");
            cn.setText("");
            pswrd.setText("");
            adminPasskey.setText("");
            roleCombo.setSelectedIndex(0);

            // Redirect to login page
            this.dispose();
            new login().setVisible(true);
        }

        rs.close();
        pst.close();
        conn.close();

    } catch(Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }


    }//GEN-LAST:event_registerbtnActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(registration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(registration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(registration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(registration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new registration().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backbtn;
    private javax.swing.JLabel background;
    private javax.swing.JTextField cn;
    private javax.swing.JPanel content;
    private javax.swing.JTextField em;
    private javax.swing.JTextField fname;
    private javax.swing.JPanel header;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel landing;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel logoo;
    private javax.swing.JPasswordField pswrd;
    private javax.swing.JButton registerbtn;
    // End of variables declaration//GEN-END:variables
}

