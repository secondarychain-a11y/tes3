package TMD.view;

import TMD.model.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.util.List;

public class GamePanel extends JPanel {
    
    public enum State { MENU, PLAYING, GAME_OVER }
    public State gameState = State.MENU; 
    
    // --- ENTITIES ---
    private Player player;
    private List<GameObject> aliens;
    private List<EnemyBullet> enemyBullets;
    private List<PlayerBullet> playerBullets;
    private List<GameObject> obstacles;
    private List<GameObject> pots;

    // --- GAMBAR ANIMASI ---
    // Animasi Jalan (9 Frame)
    private BufferedImage[] walkDown, walkUp, walkLeft, walkRight;
    private BufferedImage[] idleDown, idleUp, idleLeft, idleRight;
    
    // GAMBAR OBJEK BARU
    private BufferedImage imgWall;
    private BufferedImage imgPot;

    // Animasi Serang/Spell (7 Frame) - BARU
    private BufferedImage[] attackDown, attackUp, attackLeft, attackRight;

    private BufferedImage[] ghostAnim;       
    private BufferedImage[] enemyBulletAnim; 
    private BufferedImage playerBulletImg;
    
    private BackgroundHandler backgroundHandler;
    
    // --- ANIMASI LOGIC ---
    private int animIndex = 0;
    private int animSpeed = 5;
    private int tick = 0;
    
    // Logic Serang (Play Once)
    public boolean isAttacking = false;
    private int attackIndex = 0;
    private int attackTick = 0;
    
    public String currentDirection = "DOWN"; 
    public boolean isPlayerMoving = false;
    private int score = 0;
    private int sisaPeluru = 0; // Untuk UI

    // Constructor
    public GamePanel() {
        this.setPreferredSize(new Dimension(1088, 640));
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        backgroundHandler = new BackgroundHandler();
        loadImages();
    }

    // Method untuk merender semua entity ke layar
    public void render(Player player, List<GameObject> aliens, List<EnemyBullet> enemyBullets, 
                       List<PlayerBullet> playerBullets, List<GameObject> obstacles, 
                       List<GameObject> pots) {
        this.player = player;
        this.aliens = aliens;
        this.enemyBullets = enemyBullets;
        this.playerBullets = playerBullets;
        this.obstacles = obstacles;
        this.pots = pots;
        this.score = player.getSkor();
        this.sisaPeluru = player.getSisaPeluru();
        
        if (gameState == State.PLAYING) {
            updateAnimation();
        }
        repaint();
    }
    
    public void setGameOver() {
        this.gameState = State.GAME_OVER;
        repaint();
    }

    // Load semua gambar dan animasi dari resources
    private void loadImages() {
        // Load Sprite Sheet dan potong-potong jadi frame animasi
        try {
            ClassLoader cl = getClass().getClassLoader();
            BufferedImage playerSheet = ImageIO.read(cl.getResource("assets/char_topdown.png"));

            // PLAYER ANIMATIONS
            if (playerSheet != null) {
                int frameW = 64; int frameH = 64;
                SpriteSheetHandler handler = new SpriteSheetHandler(playerSheet);
                
                int walkFrames = 9;
                walkUp = new BufferedImage[walkFrames]; walkLeft = new BufferedImage[walkFrames]; walkDown = new BufferedImage[walkFrames]; walkRight = new BufferedImage[walkFrames];
                for (int i = 0; i < walkFrames; i++) {
                    walkUp[i] = handler.crop(i, 8, frameW, frameH); walkLeft[i] = handler.crop(i, 9, frameW, frameH);
                    walkDown[i] = handler.crop(i, 10, frameW, frameH); walkRight[i] = handler.crop(i, 11, frameW, frameH);
                }
                idleUp = new BufferedImage[]{walkUp[0]}; idleLeft = new BufferedImage[]{walkLeft[0]};
                idleDown = new BufferedImage[]{walkDown[0]}; idleRight = new BufferedImage[]{walkRight[0]};
                
                int attackFrames = 7;
                attackUp = new BufferedImage[attackFrames]; attackLeft = new BufferedImage[attackFrames]; attackDown = new BufferedImage[attackFrames]; attackRight = new BufferedImage[attackFrames];
                for (int i = 0; i < attackFrames; i++) {
                    attackUp[i] = handler.crop(i, 0, frameW, frameH); attackLeft[i] = handler.crop(i, 1, frameW, frameH);
                    attackDown[i] = handler.crop(i, 2, frameW, frameH); attackRight[i] = handler.crop(i, 3, frameW, frameH);
                }
            }
            
            // --- LOAD ANIMASI HANTU ---
            ghostAnim = new BufferedImage[11];
            for (int i = 0; i <= 10; i++) {
                String num = String.format("%02d", i);
                try { ghostAnim[i] = ImageIO.read(cl.getResource("assets/skeleton-animation_" + num + ".png")); } catch (Exception e){}
            }

            // 1. Peluru Musuh (musuh.png - Biru)
            try {
                if (cl.getResource("assets/musuh.png") != null) {
                    BufferedImage enemyBulletRaw = ImageIO.read(cl.getResource("assets/musuh.png"));
                    enemyBulletAnim = new BufferedImage[]{enemyBulletRaw};
                } else {
                    System.err.println("File musuh.png tidak ditemukan!");
                }
            } catch (Exception e) { e.printStackTrace(); }

            // 2. Peluru Player (orang.png - Kuning)
            try {
                if (cl.getResource("assets/orang.png") != null) {
                    playerBulletImg = ImageIO.read(cl.getResource("assets/orang.png"));
                } else {
                    System.err.println("File orang.png tidak ditemukan!");
                }
            } catch (Exception e) { e.printStackTrace(); }

            // --- LOAD POT ---
            try {
                // Pastikan nama file sesuai (pot.png)
                if (cl.getResource("assets/pot.png") != null) {
                    imgPot = ImageIO.read(cl.getResource("assets/pot.png"));
                } else {
                    System.err.println("File pot.png tidak ditemukan!");
                }
            } catch (Exception e) { e.printStackTrace(); }

        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateAnimation() {
        // Update Animasi Jalan
        tick++;
        if (tick >= animSpeed) {
            tick = 0;
            animIndex++;
            if (animIndex >= 9) animIndex = 0; // Max frame jalan
        }

        // Update Animasi Serang (Jika sedang menyerang)
        if (isAttacking) {
            attackTick++;
            if (attackTick >= 3) { // Kecepatan animasi serang
                attackTick = 0;
                attackIndex++;
                if (attackIndex >= 7) { // Max frame serang (7 frame)
                    isAttacking = false; // Selesai menyerang
                    attackIndex = 0;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // --- GAMBAR BACKGROUND ---
        if (backgroundHandler != null) backgroundHandler.draw(g, getWidth(), getHeight());
        
        // --- GAMBAR POT ---
        if (pots != null && imgPot != null) {
            for (GameObject pot : pots) {
                g.drawImage(imgPot, pot.getX(), pot.getY(), pot.getWidth(), pot.getHeight(), null);
            }
        }
        // DEBUG MODE: Aktifkan ini kalau mau lihat kotak merah hitboxnya
        
        // if (obstacles != null) {
        //     g.setColor(new Color(255, 0, 0, 100)); 
        //     for (GameObject obj : obstacles) {
        //         g.fillRect(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
        //     }
        // }
                
        // --- GAMBAR PLAYER & ENTITAS LAIN ---
        if (player != null) drawPlayer(g, player);
        drawEntities(g);
        drawUI(g);
                
        // --- GAMBAR GAME OVER ---
        if (gameState == State.GAME_OVER) { drawGameOver(g); return; }
    }

    private void drawPlayer(Graphics g, Player p) {
        BufferedImage[] currentAnim = null;
        int frameToDraw = 0;

        // 1. TENTUKAN ANIMASI APA YANG DIPAKAI
        if (isAttacking) {
            // Logika Serang
            switch (currentDirection) {
                case "UP":    currentAnim = attackUp; break;
                case "DOWN":  currentAnim = attackDown; break;
                case "LEFT":  currentAnim = attackLeft; break;
                case "RIGHT": currentAnim = attackRight; break;
            }
            frameToDraw = attackIndex; 
        } else {
            // Logika Jalan / Idle
            if (isPlayerMoving) {
                switch (currentDirection) {
                    case "UP":    currentAnim = walkUp; break;
                    case "DOWN":  currentAnim = walkDown; break;
                    case "LEFT":  currentAnim = walkLeft; break;
                    case "RIGHT": currentAnim = walkRight; break;
                }
            } else {
                switch (currentDirection) {
                    case "UP":    currentAnim = idleUp; break;
                    case "DOWN":  currentAnim = idleDown; break;
                    case "LEFT":  currentAnim = idleLeft; break;
                    case "RIGHT": currentAnim = idleRight; break;
                }
            }
            
            if (currentAnim != null && currentAnim.length > 0) {
                frameToDraw = animIndex % currentAnim.length;
            }
        }

        // 2. GAMBAR KE LAYAR (Hanya jika animasi tidak null)
        if (currentAnim != null && currentAnim.length > 0 && frameToDraw < currentAnim.length) {
            if (currentAnim[frameToDraw] != null) {
                // Gambar player ukuran 64x64 
                g.drawImage(currentAnim[frameToDraw], p.getX(), p.getY(), 64, 64, null);
            }
        } else {
            // JAGA-JAGA: Jika gambar gagal load, gambar kotak merah biar player tetap kelihatan
            g.setColor(Color.MAGENTA);
            g.fillRect(p.getX(), p.getY(), 40, 40);
        }
    }

    private void drawEntities(Graphics g) {
        // Gambar Hantu
        if (aliens != null && ghostAnim != null && ghostAnim.length > 0) {
            for (GameObject alien : aliens) {
                int frame = animIndex % ghostAnim.length;
                if (ghostAnim[frame] != null) g.drawImage(ghostAnim[frame], alien.getX(), alien.getY(), alien.getWidth(), alien.getHeight(), null);
            }
        }
        
        // --- PELURU MUSUH (Pakai musuh.png) ---
        if (enemyBullets != null) {
            for (EnemyBullet b : enemyBullets) {
                if (enemyBulletAnim != null && enemyBulletAnim.length > 0 && enemyBulletAnim[0] != null) {
                    // Gambar musuh.png
                    g.drawImage(enemyBulletAnim[0], b.getX(), b.getY(), b.getWidth(), b.getHeight(), null);
                } else {
                    // Fallback: Kotak Putih kalau gambar gagal
                    g.setColor(Color.WHITE); 
                    g.fillRect(b.getX(), b.getY(), b.getWidth(), b.getHeight());
                }
            }
        }
        
        // --- PELURU PLAYER (Pakai orang.png) ---
        if (playerBullets != null) {
            for (PlayerBullet bullet : playerBullets) {
                if (playerBulletImg != null) {
                    // Gambar orang.png
                    g.drawImage(playerBulletImg, bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight(), null);
                } else {
                    // Fallback: Kotak Kuning kalau gambar gagal
                    g.setColor(Color.YELLOW);
                    g.fillRect(bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight());
                }
            }
        }
    }
    
    // Method untuk menggambar UI (Score, Ammo, dll)
    private void drawUI(Graphics g) {
        // Gambar Score dan Sisa Peluru di pojok kiri atas
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + score, 20, 30);
        g.setColor(Color.CYAN); g.drawString("Ammo: " + sisaPeluru, 20, 50);
    }
    
    // Method untuk menggambar layar Game Over
    private void drawGameOver(Graphics g) {
        // Overlay gelap
        g.setColor(new Color(0, 0, 0, 150)); 
        g.fillRect(0, 0, getWidth(), getHeight());
        // Teks Game Over
        g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("GAME OVER", 380, 250);
        // Teks Score Akhir
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Final Score: " + score, 480, 330);
        // Instruksi Restart / Menu
        g.setColor(Color.YELLOW);
        g.drawString("Tekan 'R' untuk Restart", 450, 400);
        g.drawString("Tekan 'M' untuk Menu", 450, 430);
    }
}

// Helper
class SpriteSheetHandler {
    private BufferedImage sheet;
    public SpriteSheetHandler(BufferedImage sheet) { this.sheet = sheet; }
    public BufferedImage crop(int col, int row, int w, int h) {
        int x = col * w; 
        int y = row * h; 
        return sheet.getSubimage(x, y, w, h);
    }
}