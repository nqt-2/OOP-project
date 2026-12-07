package io.github.nqt2.GunnyReloaded.managers;


import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;

import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.entities.Explosion;
import io.github.nqt2.GunnyReloaded.entities.Player;
import io.github.nqt2.GunnyReloaded.entities.Projectile;
import io.github.nqt2.GunnyReloaded.world.Terrain;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ProjectilePlayerHandler {
    public final ArrayList<Projectile> activeProjectiles;
    private Stage ingameStage;

    public ProjectilePlayerHandler(Stage stage) {
        this.activeProjectiles = new ArrayList<>();
        ingameStage = stage;
    }
    
    /**
     * Vòng lặp cập nhật tối ưu (1 pass):
     * 1. Nhích vị trí đạn (Move)
     * 2. Check va chạm lập tức (Check Collision)
     * 3. Xóa đạn dead/nổ ra khỏi danh sách (Clean up)
     */
    public void update(float dt, Terrain terrain, List<Player> characters, float grav) {
        int size = activeProjectiles.size();
        for(int i=0; i<size; i++){
            activeProjectiles.get(i).update(dt, grav);
            checkCollision(activeProjectiles.get(i), terrain, characters);
        }
        activeProjectiles.removeIf(Projectile::isDestroyed);
    }
    
    public boolean checkCollision(Projectile projectile, Terrain terrain, List<Player> characters) {
        // 1. Cụm: Projectile vs Terrain (ĐÃ MỞ COMMENT VÀ SỬA LẠI CHO ĐÚNG)
        // Lấy tọa độ hiện tại của viên đạn để check xem điểm đó có phải là đất cứng (Solid) không
        float bulletX = projectile.getPosition().x;
        float bulletY = projectile.getPosition().y;

        if (bulletX < 0 || bulletX >= terrain.getMapWidth() || bulletY < 0) {
            projectile.destroyProjectile();
            return true;
        }

        // Xóa vật trang trí nếu đạn bay ngang quệt trúng (bán kính thân đạn ~8px) nhưng không làm nổ đạn
        terrain.destroyDecorInRadius(bulletX, bulletY, 8);

        if (terrain.isSolid(bulletX, bulletY)) {
            triggerExplosion(projectile, terrain, characters);
            return true;
        }

        // 2. Cụm: Projectile vs Character
        for (Character character : characters) {

            if (character.getBounds().contains(projectile.getPosition())) {
                triggerExplosion(projectile, terrain, characters);
                return true;
            }
        }
        return false;
    }

    private void triggerExplosion(Projectile projectile, Terrain terrain, List<Player> characters) {
        float x = projectile.getPosition().x, y = projectile.getPosition().y;
        int explrad = projectile.getExplosionRadius();
        projectile.destroyProjectile(ingameStage, activeProjectiles);
        // Đục hố địa hình
        terrain.destroyTerrain(x, y, explrad);
        
        // Gây sát thương AOE lan ra các nhân vật lân cận
        for (Character c : characters) {
            if (c.getBounds().overlaps(projectile.getBlastHitbox())) {
                c.takeDamage(projectile.getDamage(), projectile);
            }
        }
        
    }

    public void render(SpriteBatch batch, float spin) {
        for (Projectile projectile : activeProjectiles) {
            projectile.render(batch, spin);
        }
    }

    public void render(SpriteBatch batch) {
        for (Projectile projectile : activeProjectiles) {
            projectile.render(batch);
        }
    }
    /**
     * Kiểm tra xem tất cả đạn đã biến mất hết chưa.
     * Cực kỳ quan trọng cho TurnManager: Khi đạn bay hết -> Kết thúc lượt bắn -> Đổi lượt sang Bot/Player 2.
     */
    public boolean isAllProjectilesDestroyed() {
        return activeProjectiles.isEmpty();
    }
    
}
