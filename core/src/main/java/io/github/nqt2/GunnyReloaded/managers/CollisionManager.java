package io.github.nqt2.GunnyReloaded.managers;

import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.world.Terrain;
import io.github.nqt2.GunnyReloaded.entities.Player;
import  io.github.nqt2.GunnyReloaded.entities.Projectile;

import java.util.List;

public class CollisionManager {
    /**
     * Kiểm tra va chạm cho từng viên đạn trong frame
     */
    public boolean checkCollision(Projectile projectile, Terrain terrain, List<Character> characters) {
        // 1. Cụm: Projectile vs Terrain (ĐÃ MỞ COMMENT VÀ SỬA LẠI CHO ĐÚNG)
        // Lấy tọa độ hiện tại của viên đạn để check xem điểm đó có phải là đất cứng (Solid) không
        float bulletX = projectile.getPosition().x;
        float bulletY = projectile.getPosition().y;

        if (terrain.isSolid(bulletX, bulletY)) {
            triggerExplosion(projectile, terrain, characters);
            return true;
        }

        // 2. Cụm: Projectile vs Character
        for (Character character : characters) {
            
            if (character instanceof Player) { 
            continue; // Bỏ qua người chơi chính, chỉ check va chạm với Enemy/Bot
            }

            if (character.getBounds().contains(projectile.getPosition())) {
                triggerExplosion(projectile, terrain, characters);
                return true;
            }
        }
        return false;
    }

    private void triggerExplosion(Projectile projectile, Terrain terrain, List<Character> characters) {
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
    // 3. Cụm: Character vs Terrain (Xử lý trọng lực rơi tự do khi đất bị đục thủng dưới chân)
    public void updateCharacterPhysics(List<Character> characters, Terrain terrain, float dt) {
        for (Character c : characters) {
            // Kiểm tra xem phía dưới chân nhân vật có còn đất không
            // Nếu không -> c.setGrounded(false) để rơi tự do
        }
    }
}
