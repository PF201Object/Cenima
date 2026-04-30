package config;

import ADMINN.admindashboard;
import USERS.userdashboard;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import net.proteanit.sql.DbUtils;

public class config {

    // Connection Method to SQLite with Auto Database Creation
    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection("jdbc:sqlite:cinemacho.db");
            System.out.println("Connection Successful");
            
            // Initialize database tables if they don't exist
            initializeDatabase(con);
            
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e);
        }
        return con;
    }
    
    // Method to initialize database tables automatically
    private static void initializeDatabase(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            
            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "fullname TEXT NOT NULL," +
                    "email TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "contact TEXT," +
                    "role TEXT DEFAULT 'user'," +
                    "status TEXT DEFAULT 'Active'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createUsersTable);
            
            // Create products table
            String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "movie_name TEXT NOT NULL," +
                    "price REAL NOT NULL," +
                    "status TEXT DEFAULT 'Available'," +
                    "description TEXT," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createProductsTable);
            
            // Create orders table
            String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "product_id INTEGER NOT NULL," +
                    "quantity INTEGER NOT NULL DEFAULT 1," +
                    "total_price REAL NOT NULL," +
                    "order_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "status TEXT DEFAULT 'Pending'," +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE" +
                    ")";
            stmt.execute(createOrdersTable);
            
            // Insert default admin and sample data if tables are empty
            insertDefaultData(conn);
            
            stmt.close();
            System.out.println("Database initialized successfully!");
            
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
    // Method to insert default data
   private static void insertDefaultData(Connection conn) {
        try {
            // Check if users table is empty
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
            int userCount = 0;
            if (rs.next()) {
                userCount = rs.getInt("count");
            }
            rs.close();
            
            if (userCount == 0) {
                System.out.println("Inserting default data...");
                
                // Insert default admin
                String insertAdmin = "INSERT INTO users (fullname, email, password, contact, role, status) " +
                        "VALUES ('Admin User', 'admin@cinema.com', 'admin123', '09123456789', 'admin', 'Active')";
                stmt.execute(insertAdmin);
                
                // Insert default users
                String insertUsers = "INSERT INTO users (fullname, email, password, contact, role, status) VALUES " +
                        "('John Doe', 'john@example.com', 'user123', '09234567890', 'user', 'Active')," +
                        "('Jane Smith', 'jane@example.com', 'user123', '09345678901', 'user', 'Active')," +
                        "('Test User', 'test@gmail.com', 'test123', '09456789012', 'user', 'Active')";
                stmt.execute(insertUsers);
                
                // Insert sample products (movies)
                String insertProducts = "INSERT INTO products (movie_name, price, status, description) VALUES " +
                        "('Predator Badlands', 350.00, 'Available', 'Action thriller movie')," +
                        "('Dora and the Lost City of Gold', 280.00, 'Available', 'Adventure family movie')," +
                        "('Pokemon: Detective Pikachu', 300.00, 'Available', 'Animated adventure')," +
                        "('Fast & Furious X', 380.00, 'Available', 'Action racing movie')," +
                        "('The Batman', 400.00, 'Available', 'Superhero thriller')," +
                        "('Oppenheimer', 420.00, 'Available', 'Historical drama')," +
                        "('Barbie', 350.00, 'Available', 'Comedy fantasy')," +
                        "('Spider-Man: Across the Spider-Verse', 390.00, 'Available', 'Animated superhero')," +
                        "('John Wick: Chapter 4', 400.00, 'Available', 'Action thriller')," +
                        "('Mission: Impossible - Dead Reckoning', 380.00, 'Available', 'Action spy film')";
                stmt.execute(insertProducts);
                
                // Insert sample orders
                String insertOrders = "INSERT INTO orders (user_id, product_id, quantity, total_price, status) VALUES " +
                        "(2, 1, 2, 700.00, 'Completed')," +
                        "(2, 3, 1, 300.00, 'Pending')," +
                        "(3, 5, 2, 800.00, 'Completed')," +
                        "(3, 7, 3, 1050.00, 'Cancelled')," +
                        "(4, 2, 1, 280.00, 'Pending')";
                stmt.execute(insertOrders);
                
                System.out.println("Default data inserted successfully!");
            }
            
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("Error inserting default data: " + e.getMessage());
        }
    }

    public void addRecord(String sql, Object... values) {
        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                if (values[i] instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) values[i]);
                } else if (values[i] instanceof Double) {
                    pstmt.setDouble(i + 1, (Double) values[i]);
                } else if (values[i] instanceof Float) {
                    pstmt.setFloat(i + 1, (Float) values[i]);
                } else if (values[i] instanceof Long) {
                    pstmt.setLong(i + 1, (Long) values[i]);
                } else if (values[i] instanceof Boolean) {
                    pstmt.setBoolean(i + 1, (Boolean) values[i]);
                } else if (values[i] instanceof java.util.Date) {
                    pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime()));
                } else if (values[i] instanceof java.sql.Date) {
                    pstmt.setDate(i + 1, (java.sql.Date) values[i]);
                } else if (values[i] instanceof java.sql.Timestamp) {
                    pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]);
                } else {
                    pstmt.setString(i + 1, values[i].toString());
                }
            }

            pstmt.executeUpdate();
            System.out.println("Record added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
    }

    public String authenticate(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }
        return null;
    }

    public void displayData(String sql, javax.swing.JTable table) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            table.setModel(DbUtils.resultSetToTableModel(rs));

        } catch (SQLException e) {
            System.out.println("Error displaying data: " + e.getMessage());
        }
    }

    public void displayData(String sql, javax.swing.JTable table, Object... params) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                table.setModel(DbUtils.resultSetToTableModel(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error displaying data: " + e.getMessage());
        }
    }
    
    public ResultSet getUserByCredentials(String email, String password) {
        try {
            Connection conn = connectDB();
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            System.out.println("Error getting user: " + e.getMessage());
            return null;
        }
    }
    
    // Additional helper methods
    public boolean isTableExists(String tableName) {
        try (Connection conn = connectDB();
             ResultSet rs = conn.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking table: " + e.getMessage());
            return false;
        }
    }
    
    public void executeUpdate(String sql, Object... params) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Error executing update: " + e.getMessage());
        }
    }
}