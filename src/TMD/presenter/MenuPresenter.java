package TMD.presenter;

import TMD.model.TBenefitTable;
import TMD.model.Player; 
import TMD.view.MenuView;
import TMD.view.GamePanel;
import javax.swing.JFrame;
import javax.swing.JOptionPane; // Untuk pesan error
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class MenuPresenter {
    private MenuView view;
    private TBenefitTable model;

    public MenuPresenter(MenuView view, TBenefitTable model) {
        this.view = view;
        this.model = model;

        // 1. Load Data dari Database saat Menu dibuka
        loadData();

        // 2. Listener Tombol Play
        this.view.setPlayAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        
        // 3. Listener Tombol Quit
        this.view.setQuitAction(e -> System.exit(0));
        // --- LISTENER KLIK TABEL ---
        this.view.addTableMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                // Ambil nama dari baris yang diklik
                String selectedName = view.getSelectedUsername();
                
                // Kalau ada isinya, masukkan ke kotak input
                if (selectedName != null) {
                    view.setUsernameInput(selectedName);
                }
            }
        });
    }

    private void loadData() {
        // Ambil data dari Model (Database)
        List<Player> players = model.getAllPlayers();
        // Kirim ke View (Tabel)
        view.setTableData(players);
    }
    
    private void startGame() {
        String username = view.getUsernameInput();
        
        if (!username.trim().isEmpty()) {
            System.out.println("Login sebagai: " + username);
            
            // --- BUKA GAME WINDOW ---
            view.dispose(); // Tutup Menu
            
            JFrame gameWindow = new JFrame("Hide and Seek - User: " + username);
            gameWindow.setSize(1088, 640); // Sesuai ukuran GamePanel
            gameWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            gameWindow.setResizable(false);
            
            GamePanel gamePanel = new GamePanel();
            gameWindow.add(gamePanel);
            gameWindow.pack();
            gameWindow.setLocationRelativeTo(null);
            gameWindow.setVisible(true);
            
            // Start Game Logic
            GamePresenter gp = new GamePresenter(gamePanel);
            
            // SET USERNAME KE PLAYER
            gp.getPlayer().setUsername(username); 
            
            gamePanel.requestFocusInWindow();
            
        } else {
            JOptionPane.showMessageDialog(view, 
                "Username tidak boleh kosong!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
}