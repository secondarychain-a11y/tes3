package TMD.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_tmd";
    private static final String USER = "root";
    private static final String PASS = ""; 

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }

    // Upsert: Update or Insert
    public static void saveGameData(String name, int newScore, int newMeleset, int sisaPeluru) {
        // 1. Cek user sudah ada atau belum
        String checkSql = "SELECT skor, meleset FROM tbenefit WHERE username = ?";
        String insertSql = "INSERT INTO tbenefit (username, skor, meleset, peluru) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE tbenefit SET skor = ?, meleset = ?, peluru = ? WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            
            checkStmt.setString(1, name);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // --- USER SUDAH ADA (UPDATE AKUMULASI) ---
                int oldScore = rs.getInt("skor");
                int oldMeleset = rs.getInt("meleset");
                
                // Skor & Meleset bertambah, Peluru ditimpa sisa terakhir
                int totalScore = oldScore + newScore;
                int totalMeleset = oldMeleset + newMeleset;
                
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, totalScore);
                    updateStmt.setInt(2, totalMeleset);
                    updateStmt.setInt(3, sisaPeluru); // Sisa peluru disimpan untuk game next
                    updateStmt.setString(4, name);
                    updateStmt.executeUpdate();
                }
                System.out.println("Data Lama Diupdate! Total Skor: " + totalScore);

            } else {
                // --- USER BARU (INSERT) ---
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, name);
                    insertStmt.setInt(2, newScore);
                    insertStmt.setInt(3, newMeleset);
                    insertStmt.setInt(4, sisaPeluru);
                    insertStmt.executeUpdate();
                }
                System.out.println("User Baru Disimpan!");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}