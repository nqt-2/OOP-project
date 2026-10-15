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
    private CollisionManager collisionManager;

    public ProjectilePlayerHandler(CollisionManager collisionManager) {
        this.activeProjectiles = new ArrayList<>();
        this.collisionManager = collisionManager;
    }
    /**
     * Kích hoạt hành động bắn đạn từ Player
     */
    public void fire(Player player, float power, float windForce, TextureRegion bulletTexture) {
        if (player == null) return;

        // Tính toán vị trí nòng súng xuất phát (ở giữa Hitbox của Player)
        float spawnX = player.getPosition().x + player.getBounds().width / 2f;
        float spawnY = player.getPosition().y + player.getBounds().height / 2f;

        float shootAngle = player.getShootAngle();

        // Tạo viên đạn mới và đưa vào danh sách active
        Projectile projectile = new Projectile(spawnX, spawnY, shootAngle, power, windForce, bulletTexture);
        activeProjectiles.add(projectile);
    }

    public void fire(Player player, float power, float windForce, float windeff, int exploseRadius, int dmg,  TextureRegion bulletTexture) {
        if (player == null) return;

        // Tính toán vị trí nòng súng xuất phát (ở giữa Hitbox của Player)
        float spawnX = player.getPosition().x + player.getBounds().width / 2f;
        float spawnY = player.getPosition().y + player.getBounds().height / 2f;

        float shootAngle = player.getShootAngle();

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
    public void update(float dt, Terrain terrain, List<Character> characters) {
        Iterator<Projectile> iterator = activeProjectiles.iterator();

        while (iterator.hasNext()) {
            Projectile projectile = iterator.next();

            // 1. Đạn tự tính gia tốc, vận tốc, vị trí mới & thời gian sống
            projectile.update(dt);

            // 2. Kiểm tra va chạm ngay tại vị trí vừa nhích đến
            if (collisionManager != null) {
                boolean isCollided = collisionManager.checkCollision(projectile, terrain, characters);
                if (isCollided) {
                    projectile.destroyProjectile(); // Đã va chạm -> Kích hoạt nổ/hủy
                }
            }

            // 3. Nếu đạn đã nổ hoặc hết 7s sống -> Dọn dẹp lập tức khỏi danh sách
            if (projectile.isDestroyed()) {
                iterator.remove();
            }
        }
    }
    /**
     * Render toàn bộ đạn đang bay trên màn hình
     */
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
    public void setCollisionManager(CollisionManager collisionManager) {
        this.collisionManager = collisionManager;
    }
}
