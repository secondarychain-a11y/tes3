package TMD.view;
import TMD.model.Player;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.imageio.ImageIO;

public class MenuView extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfUsername;
    private JButton btnPlay, btnQuit;
    private BufferedImage bgImage;

    public MenuView() {
        setTitle("Banish The Ghosts - Main Menu");
        setSize(800, 600); // Ukuran agak besar biar background kelihatan
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Tengah Layar

        // 1. LOAD IMAGE BACKGROUND
        try {
            // Pastikan file gambar ada di folder src/assets/
            ClassLoader cl = getClass().getClassLoader();
            bgImage = ImageIO.read(cl.getResource("assets/Dark Manor.jpeg"));
        } catch (Exception e) {
            System.err.println("Gagal load background menu: " + e.getMessage());
        }

        // 2. BUAT PANEL BACKGROUND (Content Pane)
        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout()); // Layout utama
        setContentPane(mainPanel);

        // --- A. JUDUL (ATAS) ---
        JLabel lblTitle = new JLabel("BANISH THE GHOSTS", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 30));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(new EmptyBorder(30, 0, 20, 0)); // Padding
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // --- B. TABEL (TENGAH - TRANSPARAN) ---
        JPanel panelTable = new JPanel(new BorderLayout());
        panelTable.setOpaque(false); 
        panelTable.setBorder(new EmptyBorder(0, 50, 20, 50)); 

        String[] columns = {"Username", "Skor", "Peluru Meleset", "Sisa Peluru"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.setShowGrid(false); // Hilangkan garis grid biar lebih bersih
        
        // --- TRANSPARANSI ---
        table.setOpaque(false);
        // Warna background tabel semi-transparan (Hitam pudar)
        table.setBackground(new Color(0, 0, 0, 150)); 
        table.setForeground(Color.WHITE); // Tulisannya putih biar kebaca
        table.setSelectionBackground(new Color(50, 205, 50, 100)); // Warna saat diklik (Hijau pudar)
        table.setSelectionForeground(Color.WHITE);
        
        // Header juga dibikin semi-transparan
        table.getTableHeader().setBackground(new Color(0, 0, 0, 200));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false); // Scrollpane transparan
        scrollPane.getViewport().setOpaque(false); // Viewport transparan
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100))); // Garis tepi tipis
        
        panelTable.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(panelTable, BorderLayout.CENTER);

        // --- C. INPUT & TOMBOL (BAWAH) ---
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20)); // Rata Kanan
        panelBottom.setOpaque(false); // Transparan biar background kelihatan
        
        JLabel lblUser = new JLabel("Username:");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        tfUsername = new JTextField(15);
        
        btnPlay = new JButton("PLAY");
        btnPlay.setBackground(new Color(50, 205, 50)); // Hijau
        btnPlay.setForeground(Color.WHITE);
        btnPlay.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        btnQuit = new JButton("QUIT");
        btnQuit.setBackground(new Color(178, 34, 34)); // Merah
        btnQuit.setForeground(Color.WHITE);
        btnQuit.setFont(new Font("SansSerif", Font.BOLD, 14));

        panelBottom.add(lblUser);
        panelBottom.add(tfUsername);
        panelBottom.add(btnPlay);
        panelBottom.add(btnQuit);
        
        mainPanel.add(panelBottom, BorderLayout.SOUTH);
    }

    // --- CLASS PANEL KHUSUS BACKGROUND ---
    private class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                // Gambar background memenuhi panel
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
                
                // Tambah efek gelap (Overlay hitam transparan) biar tulisan terbaca
                g.setColor(new Color(0, 0, 0, 100)); // Hitam opacity 40%
                g.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g.setColor(Color.DARK_GRAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    // --- METHOD PENGHUBUNG PRESENTER ---
    
    public void setTableData(List<Player> players) {
        tableModel.setRowCount(0);
        for (Player p : players) {
            tableModel.addRow(new Object[]{
                p.getUsername(), p.getSkor(), p.getPeluruMeleset(), p.getSisaPeluru()
            });
        }
    }
    
    public String getUsernameInput() {
        return tfUsername.getText();
    }
    
    public void setPlayAction(ActionListener a) {
        btnPlay.addActionListener(a);
    }
    
    public void setQuitAction(ActionListener a) {
        btnQuit.addActionListener(a);
    }

    // --- METHOD TAMBAHAN UNTUK KLIK TABEL ---

    // 1. Method untuk mengisi kolom input username
    public void setUsernameInput(String name) {
        tfUsername.setText(name);
    }

    // 2. Method untuk mengambil username dari baris yang dipilih
    public String getSelectedUsername() {
        int row = table.getSelectedRow();
        if (row != -1) {
            // Ambil data dari kolom 0 (Username)
            return table.getValueAt(row, 0).toString();
        }
        return null;
    }

    // 3. Method untuk mendaftarkan Mouse Listener ke Tabel
    public void addTableMouseListener(java.awt.event.MouseAdapter adapter) {
        table.addMouseListener(adapter);
    }
}
