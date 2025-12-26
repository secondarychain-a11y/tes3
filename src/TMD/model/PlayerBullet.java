package TMD.model;

public class PlayerBullet extends GameObject {
    private String direction;

    public PlayerBullet(int x, int y, String direction) {
        // x, y, width=30, height=30, speed=10
        super(x, y, 30, 30, 10); 
        this.direction = direction;
        
        // Ubah bentuk peluru jadi vertikal kalau nembak atas/bawah
        if (direction.equals("UP") || direction.equals("DOWN")) {
            setWidth(30);
            setHeight(30);
        }
    }

    public void update() {
        switch (direction) {
            case "UP":    y -= speed; break;
            case "DOWN":  y += speed; break;
            case "LEFT":  x -= speed; break;
            case "RIGHT": x += speed; break;
        }
    }
}