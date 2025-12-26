package TMD.presenter;

import TMD.model.*;
import TMD.view.GamePanel;
import TMD.view.MenuView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import java.awt.Rectangle;
import java.awt.Window;
import javax.swing.JOptionPane;

public class GamePresenter implements KeyListener, ActionListener {
    private GamePanel view;
    private Player player;
    private List<GameObject> aliens;
    private List<EnemyBullet> enemyBullets;
    private List<PlayerBullet> playerBullets;
    private int peluruMeleset = 0;
    // DUA JENIS OBSTACLES
    private List<GameObject> obstacles; // Solid (Dinding, Meja)
    private List<GameObject> ledges;    // Satu Arah (Pagar Balkon)
    private List<GameObject> pots;      // Pot Tanaman
    private Timer gameTimer;
    
    // CONFIG GAME
    private final int MAX_ENEMIES = 7; // Batas Maksimal Musuh di Layar
    
    private boolean leftPressed, rightPressed, downPressed, upPressed;

    public GamePresenter(GamePanel view) {
        this.view = view;
        this.aliens = new ArrayList<>();
        this.enemyBullets = new ArrayList<>();
        this.playerBullets = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.ledges = new ArrayList<>();
        this.pots = new ArrayList<>();

        // Setup Player di tengah layar
        this.player = new Player(512, 350, 64, 64, 5);
        this.player.setSisaPeluru(0); 

        // --- SETUP LEVEL (DINDING & POT) ---
        setupLevel();
        setupPots();

        this.view.gameState = GamePanel.State.PLAYING;

        this.view.addKeyListener(this);
        this.gameTimer = new Timer(16, this);
        this.gameTimer.start();
    }

    public Player getPlayer() {
        return this.player;
    }

    // --- METHOD BARU: ACAK POSISI POT ---
    private void setupPots() {
        pots.clear(); // Hapus pot lama
        int jumlahPot = (int)(Math.random() * 7) + 1; // 1-7 pot
        
        for (int i = 0; i < jumlahPot; i++) {
            // Area aman spawn pot
            // X: 100 - 900, Y: 150 - 500
            int randomX = (int)(Math.random() * 800) + 100;
            int randomY = (int)(Math.random() * 350) + 150;
            
            // Buat objek sementara untuk cek tabrakan
            GameObject tempPot = new GameObject(randomX, randomY, 32, 40, 0); // Ukuran Pot 32x40
            
            // Cek apakah posisi ini nabrak dinding/meja?
            boolean nabrak = false;
            for (GameObject obs : obstacles) {
                if (getObstacleBounds(obs).intersects(getObstacleBounds(tempPot))) {
                    nabrak = true; break;
                }
            }
            
            // Kalau aman (gak nabrak), tambahkan ke list
            if (!nabrak) {
                pots.add(tempPot);
            } else {
                // Kalau nabrak, ulangi index ini (biar jumlah pot tetap pas)
                i--; 
            }
        }
    }

    private void setupLevel() {
        // --- 1. OBSTACLES (SOLID) ---
        
        // Batas Ruangan
        obstacles.add(new GameObject(0, 0, 90, 640, 0));     // Tembok Kiri (Tebal)
        obstacles.add(new GameObject(1018, 0, 20, 640, 0));   // Tembok Kanan (Tebal)
        obstacles.add(new GameObject(0, 580, 1088, 60, 0));   // Tembok Bawah
        obstacles.add(new GameObject(0, 0, 1088, 110, 0));    // Tembok Atas 



        // Perapian (Lantai 1 Tengah Atas) 
        obstacles.add(new GameObject(515, 275, 100, 80, 0)); 
        
        // Meja Makan Besar (Lantai 1 Tengah Bawah) - Diperlebar
        obstacles.add(new GameObject(490, 425, 150, 60, 0)); 

        //Meja di pinggir
        obstacles.add(new GameObject(930, 160, 40, 60, 0)); 

        //Sofa kanan
        obstacles.add(new GameObject(665, 140, 70, 30, 0)); 

        //sofa Kiri
        obstacles.add(new GameObject(350, 140, 70, 30, 0)); 
        
        // --- 2. LEDGES (PAGAR BALKON) ---
        
        // Pagar Kiri (Tembok ke Tangga Kiri)
        ledges.add(new GameObject(90, 275, 120, 50, 0));
        ledges.add(new GameObject(210, 275, 10, 120, 0));
        
        // Pagar Tengah Kiri (Tangga Kiri ke Perapian)
        ledges.add(new GameObject(340, 275, 175, 50, 0));
        ledges.add(new GameObject(330, 275, 10, 120, 0));
        
        // Pagar Tengah Kanan (Perapian ke Tangga Kanan)
        ledges.add(new GameObject(615, 275, 175, 50, 0));
        ledges.add(new GameObject(790, 275, 10, 120, 0));
        
        // Pagar Kanan (Tangga Kanan ke Tembok Kanan)
        ledges.add(new GameObject(910, 275, 100, 50, 0));
        ledges.add(new GameObject(900, 275, 10, 120, 0));
    }

    private Rectangle getSmallerBounds(GameObject obj, int padding) {
        return new Rectangle(obj.getX() + padding, obj.getY() + padding, obj.getWidth() - (2 * padding), obj.getHeight() - (2 * padding));
    }
    
    private Rectangle getObstacleBounds(GameObject obj) {
        return new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
    }

    private Rectangle getPlayerHitbox(Player p) {
        int marginX = 20; // Jarak dari kiri & kanan (Bikin kurus)
        int marginY = 32; // Jarak dari ATAS (Biar hitbox turun ke kaki)
        
        return new Rectangle(
            p.getX() + marginX,                 // Posisi X digeser ke kanan
            p.getY() + marginY,                 // Posisi Y didorong ke bawah (ke kaki)
            p.getWidth() - (marginX * 2),       // Lebar diperkecil kiri-kanan
            p.getHeight() - marginY             // Tinggi dikurangi bagian kepala
        );
    }

    private void updateGame() {
        if (view.gameState != GamePanel.State.PLAYING) return;
        
        // AMBIL UKURAN LAYAR DINAMIS
        int screenWidth = view.getWidth(); 
        int screenHeight = view.getHeight();

        //1. SPAWN HANTU
        if (aliens.size() < MAX_ENEMIES) {
            if (Math.random() < 0.02) { 
                // Spawn dari BAWAH (Luar Layar)
                int startY = 650; 
                
                // Random X (Sepanjang lebar layar bagian bawah)
                int randomX = (int)(Math.random() * (screenWidth - 100)) + 50;

                aliens.add(new GameObject(randomX, startY, 40, 55, 2)); 
            }
        }

        // 2. UPDATE HANTU
        Iterator<GameObject> alienIt = aliens.iterator();
        while (alienIt.hasNext()) {
            GameObject hantu = alienIt.next();
            
            // AI Kejar Player
            if (hantu.getX() < player.getX()) hantu.setX(hantu.getX() + 1); 
            else hantu.setX(hantu.getX() - 1);
            
            if (hantu.getY() < player.getY()) hantu.setY(hantu.getY() + 1); 
            else hantu.setY(hantu.getY() - 1);
            
            // BATASI GERAK HANTU DI DALAM RUANGAN
            
            // 1. Batas Kiri (Sesuai lebar tembok kiri: 90)
            if (hantu.getX() < 90) hantu.setX(90);
            
            // 2. Batas Kanan (Posisi tembok kanan 1018 - Lebar Hantu 40 = 978)
            if (hantu.getX() > 978) hantu.setX(978);
            
            // 3. Batas Atas (Tinggi tembok atas: 110)
            if (hantu.getY() < 110) hantu.setY(110);
            
            // 4. Batas Bawah (Posisi tembok bawah 580 - Tinggi Hantu 55 = 525)
            if (hantu.getY() < 550) { 
                // Kalau hantu sudah masuk area karpet/lantai, kunci dia biar ga balik ke bawah
                if (hantu.getY() > 525) hantu.setY(525);
            }
            
            // Cek tabrakan dengan Player atau keluar layar 
            if (hantu.getY() > screenHeight + 200) alienIt.remove();
            else if (getSmallerBounds(player, 25).intersects(getSmallerBounds(hantu, 20))) {
                view.setGameOver();
            }
        }

        // 3. SPAWN PELURU MUSUH
        for (GameObject alien : aliens) {
            if (Math.random() < 0.01) enemyBullets.add(new EnemyBullet(alien.getX() + 20, alien.getY() + 40, player.getX() + 50, player.getY() + 50));
        }

        // 4. UPDATE PELURU MUSUH (Logic Meleset & Nambah Ammo)
        Iterator<EnemyBullet> bulletIt = enemyBullets.iterator();
        while (bulletIt.hasNext()) {
            EnemyBullet b = bulletIt.next();
            b.update(); 
            boolean hit = false;

            // Cek Tabrakan (Tembok, Pagar, Pot)
            for (GameObject obs : obstacles) {
                if (getSmallerBounds(b, 5).intersects(getObstacleBounds(obs))) { hit = true; break; }
            }
            if (!hit) {
                for (GameObject led : ledges) {
                    if (getSmallerBounds(b, 5).intersects(getObstacleBounds(led))) {
                        if (b.getY() > led.getY()) { hit = true; break; }
                    }
                }
            }
            if (!hit) {
                for (GameObject pot : pots) {
                    if (getSmallerBounds(b, 5).intersects(getObstacleBounds(pot))) { hit = true; break; }
                }
            }

            if (hit) { 
                bulletIt.remove(); 
                
                peluruMeleset++; // Tambah counter untuk Database
                player.setSisaPeluru(player.getSisaPeluru() + 1); // Tambah Ammo Player
                // (Opsional) Batasi max ammo biar ga kebanyakan, misal max 10
                // if (player.getSisaPeluru() > 10) player.setSisaPeluru(10);
            }
            else if (getSmallerBounds(player, 25).intersects(getSmallerBounds(b, 10))) { 
                handleGameOver(); // <--- Panggil Method Save DB
            }
            else if (b.isOffScreen(screenWidth, screenHeight)) { 
                bulletIt.remove(); 
                // Tetap dihitung meleset/dodged kalau keluar layar
                peluruMeleset++;
                player.setSisaPeluru(player.getSisaPeluru() + 1); 
            }
        }

        // 5. UPDATE PELURU PLAYER
        Iterator<PlayerBullet> pbIt = playerBullets.iterator();
        while (pbIt.hasNext()) {
            PlayerBullet pb = pbIt.next(); pb.update();
            boolean hit = false;
            
            // Cek kalau peluru keluar layar 
            if (pb.getX() > screenWidth || pb.getX() < 0 || pb.getY() > screenHeight || pb.getY() < 0) { pbIt.remove(); continue; }

            // A. Solid Wall
            for (GameObject obs : obstacles) {
                if (pb.getBounds().intersects(getObstacleBounds(obs))) { hit = true; break; }
            }

            // B. Pagar (Blokir kalau nembak dari bawah, Lolos kalau dari atas/sejajar)
            if (!hit) {
                for (GameObject led : ledges) {
                    if (pb.getBounds().intersects(getObstacleBounds(led))) {
                        // Kalau peluru dari bawah pagar (Y lebih besar), blokir
                        if (pb.getY() > led.getY()) { hit = true; break; }
                    }
                }
            }

            // C. Pot
            for (GameObject pot : pots) {
                if (pb.getBounds().intersects(getObstacleBounds(pot))) { 
                    hit = true; 
                    // OPSI: Kalau mau pot hancur ditembak, uncomment baris bawah:
                    // pots.remove(pot); 
                    break; 
                }
            }

            if (hit) { pbIt.remove(); continue; }

            // Kena Musuh
            for (int i = 0; i < aliens.size(); i++) {
                if (pb.getBounds().intersects(getSmallerBounds(aliens.get(i), 5))) {
                    aliens.remove(i); player.setSkor(player.getSkor() + 10); hit = true; break;
                }
            }
            if (hit) pbIt.remove();
        }
        
        // 6. GERAK PLAYER
        view.isPlayerMoving = false;
        int prevX = player.getX(); int prevY = player.getY();
        if (leftPressed) { player.setX(player.getX() - player.speed); view.currentDirection = "LEFT"; view.isPlayerMoving = true; }
        if (rightPressed) { player.setX(player.getX() + player.speed); view.currentDirection = "RIGHT"; view.isPlayerMoving = true; }
        if (upPressed) { player.setY(player.getY() - player.speed); view.currentDirection = "UP"; view.isPlayerMoving = true; }
        if (downPressed) { player.setY(player.getY() + player.speed); view.currentDirection = "DOWN"; view.isPlayerMoving = true; }
        
        // BATASI GERAK DI LAYAR
        if (player.getX() < 0) player.setX(0);
        if (player.getX() > screenWidth - 64) player.setX(screenWidth - 64);
        if (player.getY() < 0) player.setY(0);
        if (player.getY() > screenHeight - 64) player.setY(screenHeight - 64);

        Rectangle playerRect = getPlayerHitbox(player);
        
        // Tabrakan Obstacles
        for (GameObject obs : obstacles) {
            if (playerRect.intersects(getObstacleBounds(obs))) { player.setX(prevX); player.setY(prevY); break; }
        }
        // Tabrakan Pagar
        for (GameObject led : ledges) {
            if (playerRect.intersects(getObstacleBounds(led))) { player.setX(prevX); player.setY(prevY); break; }
        }
        // Tabrakan Pot (Player gabisa nembus pot)
        for (GameObject pot : pots) {
            if (playerRect.intersects(getObstacleBounds(pot))) { 
                player.setX(prevX); 
                player.setY(prevY); 
                break; 
            }
        }
    }

    
    private void handleGameOver() {
        if (gameTimer != null) gameTimer.stop();
        view.setGameOver();
        
        // Cek apakah username sudah ada (dari Menu)
        String currentUsername = player.getUsername();
        
        // Jaga-jaga kalau kosong , set default
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = "UnknownPlayer";
        }

        // Langsung Simpan ke Database
        DBConnection.saveGameData(
            currentUsername, 
            player.getSkor(), 
            peluruMeleset, 
            player.getSisaPeluru()
        );
            
        // Beritahu user data sudah tersimpan
        JOptionPane.showMessageDialog(view, 
            "Game Over!\nSkor " + player.getSkor() + " telah disimpan untuk " + currentUsername + ".");
        
        // (Opsional) Langsung balik ke menu atau diam di layar game over
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        // Render ulang
        List<GameObject> allObstacles = new ArrayList<>(obstacles);
        allObstacles.addAll(ledges);
        view.render(player, aliens, enemyBullets, playerBullets, allObstacles, pots);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // Handle key presses based on current game state
        if (view.gameState == GamePanel.State.MENU && code == KeyEvent.VK_ENTER) resetGame();
        else if (view.gameState == GamePanel.State.GAME_OVER) {
            if (code == KeyEvent.VK_R) resetGame();
            if (code == KeyEvent.VK_M) backToMainMenu();
        }
        // Handle key presses when playing
        else if (view.gameState == GamePanel.State.PLAYING) {
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = true;
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = true;
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
            
            // --- LOGIKA NEMBAK ---
            if (code == KeyEvent.VK_SPACE) {
                // Cek apakah punya peluru
                if (player.getSisaPeluru() > 0) {
                    player.setSisaPeluru(player.getSisaPeluru() - 1); // Kurangi Ammo
                    view.isAttacking = true; // Trigger Animasi Serang
                    
                    // Spawn Peluru
                    playerBullets.add(new PlayerBullet(
                        player.getX() + 32, 
                        player.getY() + 32, 
                        view.currentDirection
                    ));
                } else {
                    System.out.println("Out of Ammo! Dodge enemies to get more.");
                }
            }
            if (code == KeyEvent.VK_ESCAPE) backToMainMenu();
        }
    }
    
    // Method backToMainMenu 
    private void backToMainMenu() {
        // Hentikan Timer dan tutup jendela game
        if (gameTimer != null) gameTimer.stop();
        Window window = SwingUtilities.getWindowAncestor(view);
        if (window != null) window.dispose();

        // Tampilkan Menu Utama Lagi
        SwingUtilities.invokeLater(() -> {
            try {
                TBenefitTable model = new TBenefitTable();
                MenuView menuView = new MenuView();
                new MenuPresenter(menuView, model);
                menuView.setVisible(true);
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Handle key release events
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = false;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = false;
    }
    @Override public void keyTyped(KeyEvent e) {}

    private void resetGame() {
        // Reset semua
        aliens.clear(); enemyBullets.clear(); playerBullets.clear();
        player.setX(512); player.setY(350);
        player.setSkor(0);
        
        // Reset Counter Meleset
        peluruMeleset = 0; 
        
        // Untuk simpelnya kita set 0 dulu sesuai aturan "Awalnya tidak punya peluru"
        player.setSisaPeluru(0); 
        
        setupPots();
        view.gameState = GamePanel.State.PLAYING;
        if (gameTimer != null) gameTimer.start();
    }
}