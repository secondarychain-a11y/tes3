package TMD.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TBenefitTable {
    

    // Method untuk mengambil semua data pemain dari Database
    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT * FROM tbenefit ORDER BY skor DESC"; // Urutkan dari skor tertinggi
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Player p = new Player(0, 0, 0, 0, 0); // Dummy object
                
                // Set data dari database ke object Player
                
                p.setUsername(rs.getString("username")); 
                p.setSkor(rs.getInt("skor"));
                p.setPeluruMeleset(rs.getInt("meleset"));
                p.setSisaPeluru(rs.getInt("peluru"));
                
                players.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return players;
    }
}