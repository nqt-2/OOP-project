package io.github.nqt2.GunnyReloaded.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.entities.Player;
import io.github.nqt2.GunnyReloaded.entities.Projectile;
import io.github.nqt2.GunnyReloaded.world.Terrain;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ProjectilePlayerHandler {
    public final List<Projectile> activeProjectiles;

    public ProjectilePlayerHandler() {
        this.activeProjectiles = new ArrayList<>();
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

            // 2. Kiểm tra va chạm dọc theo đoạn đường vừa di chuyển (nếu đạn chưa hết thời gian sống)
            if (!projectile.isDestroyed() && checkCollision(projectile, terrain, characters)) {
                projectile.destroyProjectile(); // Đã va chạm -> Kích hoạt nổ/hủy
            }
            

            // 3. Nếu đạn đã nổ hoặc hết 7s sống -> Dọn dẹp lập tức khỏi danh sách
            if (projectile.isDestroyed()) {
                iterator.remove();
            }
        }
    }
    
    public boolean checkCollision(Projectile projectile, Terrain terrain, List<Player> characters) {
        Vector2 start = projectile.getOldPos();
        Vector2 end = projectile.getPosition();

        float dx = end.x - start.x;
        float dy = end.y - start.y;
        float distance = Vector2.len(dx, dy);
        int steps = Math.max(1, (int) Math.ceil(distance / 2f));

        for (int i = 1; i <= steps; i++) {
            float t = (float) i / steps;
            float sampleX = start.x + dx * t;
            float sampleY = start.y + dy * t;

            if (sampleX < 0 || sampleX >= terrain.getMapWidth() || sampleY < 0) {
                return true;
            }

            // Xóa vật trang trí nếu đạn bay ngang quệt trúng (bán kính thân đạn ~8px) nhưng không làm nổ đạn
            terrain.destroyDecorInRadius(sampleX, sampleY, 8);

            // 1. Cụm: Projectile vs Terrain
            if (terrain.isSolid(sampleX, sampleY)) {
                projectile.getPosition().set(sampleX, sampleY);
                triggerExplosion(projectile, terrain, characters);
                return true;
            }

            // 2. Cụm: Projectile vs Character
            for (Character character : characters) {
                if (character.getBounds().contains(sampleX, sampleY)) {
                    projectile.getPosition().set(sampleX, sampleY);
                    triggerExplosion(projectile, terrain, characters);
                    return true;
                }
            }
        }
        return false;
    }

    private void triggerExplosion(Projectile projectile, Terrain terrain, List<Player> characters) {
        projectile.destroyProjectile();
        
        float impactX = projectile.getPosition().x;
        float impactY = projectile.getPosition().y;

        // Đục hố địa hình
        terrain.destroyTerrain(impactX, impactY, projectile.getExplosionRadius());

        // Gây sát thương AOE lan ra các nhân vật lân cận (tính từ tâm hitbox)
        float blastRadius = projectile.getExplosionRadius() * 1.5f;
        for (Character c : characters) {
            float centerX = c.getPosition().x + c.getBounds().width / 2f;
            float centerY = c.getPosition().y + c.getBounds().height / 2f;
            float distance = Vector2.dst(centerX, centerY, impactX, impactY);
            if (distance <= blastRadius) {
                int damage = (int)(projectile.getDamage() * (1f - distance / blastRadius));
                c.takeDamage(Math.max(10, damage));
            }
        }
    }

    public void render(SpriteBatch batch, float spin) {
        for (Projectile projectile : activeProjectiles) {
            projectile.render(batch, spin, 20, 20);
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
    public List<Projectile> getActiveProjectiles() {
        return activeProjectiles;
    }
}
