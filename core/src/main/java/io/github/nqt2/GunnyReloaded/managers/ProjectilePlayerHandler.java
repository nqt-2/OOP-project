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
    public final List<Projectile> activeProjectiles;
    private Stage ingameStage;
    private TextureRegion explosionRegion;
    private final Explosion explosion;

    public ProjectilePlayerHandler(Stage stage, TextureRegion region) {
        this.activeProjectiles = new ArrayList<>();
        ingameStage = stage;
        explosionRegion = region;
        explosion = new Explosion(explosionRegion);
        ingameStage.addActor(explosion);
    }
    
    /**
     * Vòng lặp cập nhật tối ưu (1 pass):
     * 1. Nhích vị trí đạn (Move)
     * 2. Check va chạm lập tức (Check Collision)
     * 3. Xóa đạn dead/nổ ra khỏi danh sách (Clean up)
     */
    public void update(float dt, Terrain terrain, List<Player> characters, float grav) {
        Iterator<Projectile> iterator = activeProjectiles.iterator();

        while (iterator.hasNext()) {
            Projectile projectile = iterator.next();
            // 1. Đạn tự tính gia tốc, vận tốc, vị trí mới & thời gian sống
            projectile.update(dt, grav);

            // 2. Kiểm tra va chạm ngay tại vị trí vừa nhích đến
            if (checkCollision(projectile, terrain, characters)) {
                    projectile.destroyProjectile(); // Đã va chạm -> Kích hoạt nổ/hủy
            }
            

            // 3. Nếu đạn đã nổ hoặc hết 7s sống -> Dọn dẹp lập tức khỏi danh sách
            if (projectile.isDestroyed()) {
                iterator.remove();
            }
        }
    }
    
    public boolean checkCollision(Projectile projectile, Terrain terrain, List<Player> characters) {
        // 1. Cụm: Projectile vs Terrain (ĐÃ MỞ COMMENT VÀ SỬA LẠI CHO ĐÚNG)
        // Lấy tọa độ hiện tại của viên đạn để check xem điểm đó có phải là đất cứng (Solid) không
        float bulletX = projectile.getPosition().x;
        float bulletY = projectile.getPosition().y;

        if (bulletX < 0 || bulletX >= terrain.getMapWidth() || bulletY < 0) {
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
        explosion.explode(x, y, Math.max(explrad, 0.36f));
        projectile.destroyProjectile();
        // Đục hố địa hình
        terrain.destroyTerrain(x, y, explrad);
        
        // Gây sát thương AOE lan ra các nhân vật lân cận
        for (Character c : characters) {
            if (c.getBounds().overlaps(explosion.blast)) {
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
