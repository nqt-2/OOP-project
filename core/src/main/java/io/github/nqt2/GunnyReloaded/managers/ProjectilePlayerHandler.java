package io.github.nqt2.GunnyReloaded.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.entities.Player;
import io.github.nqt2.GunnyReloaded.entities.Projectile;
import io.github.nqt2.GunnyReloaded.world.Terrain;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ProjectilePlayerHandler {
    private final List<Projectile> activeProjectiles;

    public ProjectilePlayerHandler() {
        this.activeProjectiles = new ArrayList<>();
    }
    /**
     * Kích hoạt hành động bắn đạn từ Player
     */

    public void fire(Player player, float power, float windForce, float windeff, int exploseRadius, int dmg,  TextureRegion bulletTexture) {
        if (player == null) return;

        // Tính toán vị trí nòng súng xuất phát (ở giữa Hitbox của Player)
        float spawnX = player.getPosition().x + player.getBounds().width / 2f;
        float spawnY = player.getPosition().y + player.getBounds().height / 2f;

        float shootAngle = player.getShootAngle();
        //
        float hitBoxRadius = (float)Math.sqrt(player.getBounds().width*player.getBounds().width + player.getBounds().height*player.getBounds().height)/2;
        spawnX += hitBoxRadius*(float)Math.cos(Math.toRadians(shootAngle));
        spawnY += hitBoxRadius*(float)Math.sin(Math.toRadians(shootAngle));

        // Tạo viên đạn mới và đưa vào danh sách active
        Projectile projectile = new Projectile(spawnX, spawnY, shootAngle, power, windForce, windeff, exploseRadius, dmg, bulletTexture);
        activeProjectiles.add(projectile);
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
        projectile.destroyProjectile();
        
        // Đục hố địa hình
        terrain.destroyTerrain(projectile.getPosition().x, projectile.getPosition().y, projectile.getExplosionRadius());

        // Gây sát thương AOE lan ra các nhân vật lân cận
        for (Character c : characters) {
            float distance = c.getPosition().dst(projectile.getPosition());
            if (distance <= projectile.getExplosionRadius() * 1.5f) {
                int damage = (int)(projectile.getDamage() * (1f - distance / (projectile.getExplosionRadius() * 1.5f)));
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
