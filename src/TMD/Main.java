/*
 * ==================================================================================
 * GAME ASSET CREDITS
 * ==================================================================================
 * * 1. PLAYER CHARACTER
 * - Asset Name : Universal LPC Spritesheet Character
 * - Source     : Universal LPC Character Generator
 * - Link       : https://liberatedpixelcup.github.io/Universal-LPC-Spritesheet-Character-Generator/
 * - License    : CC-BY-SA 3.0 / GPL 3.0 (Liberated Pixel Cup)
 * * 2. ENEMY CHARACTER (GHOST)
 * - Asset Name : Spooky Ghost Sprites Free Game Asset
 * - Creator    : Bevouliin
 * - Source     : Bevouliin.com
 * - Link       : https://bevouliin.com/spooky-ghost-sprites-free-game-asset/
 * * 3. MENU BACKGROUND
 * - Asset Name : Dark Manor Pixel Art
 * - Source     : Pinterest
 * - Link       : https://id.pinterest.com/pin/37295503159488350/
 * * 4. Game Background
 * - Asset Name : Haunted Mansion
 * - Creator    : @jakedrakee4
 * - Source     : Comissioned
 * * 5. Bullet Image & Pot
 * - Asset Name : Bullet PNG & Pot PNG
 * - Creator    : @jakedrakee4
 * - Source     : Comissioned
 * * ==================================================================================
 */
package TMD;

import TMD.model.TBenefitTable;
import TMD.presenter.MenuPresenter;
import TMD.view.MenuView;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Jalankan GUI di Thread yang aman (Best Practice Java Swing)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // 1. Siapkan Model (Koneksi Database)
                    TBenefitTable model = new TBenefitTable();

                    // 2. Siapkan View (Tampilan Menu Awal)
                    MenuView view = new MenuView();

                    // 3. Hubungkan dengan Presenter
                    new MenuPresenter(view, model);

                    // 4. Tampilkan Layar
                    view.setVisible(true);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}