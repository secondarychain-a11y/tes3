package TMD.view;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class BackgroundHandler {
    private BufferedImage bgImage;

    public BackgroundHandler() {
        try {
            // Load gambar background dari resources
            bgImage = ImageIO.read(getClass().getResource("/assets/background1.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics g, int screenWidth, int screenHeight) {
        if (bgImage != null) {
            // Gambar dibuat pas ke layar 
            g.drawImage(bgImage, 0, 0, screenWidth, screenHeight, null);
        }
    }
}