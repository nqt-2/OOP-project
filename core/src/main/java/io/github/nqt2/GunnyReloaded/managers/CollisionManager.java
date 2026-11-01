package io.github.nqt2.GunnyReloaded.managers;

import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.world.Terrain;
import io.github.nqt2.GunnyReloaded.entities.Player;
import  io.github.nqt2.GunnyReloaded.entities.Projectile;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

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
    public static final float MAX_STEP_UP = 12f;    // Có thể leo qua bậc cao tối đa 12 pixel
    public static final float MAX_STEP_DOWN = 16f;  // Có thể bước xuống bậc sâu tối đa 16 pixel

    public void updateCharacterPhysics(List<Character> characters, Terrain terrain, float dt, float gravity) {
        for (Character character : characters) {
            if (character.getCurrentState() == Character.State.DEAD) continue;

            if (character.isGrounded()) {
            // --- TRƯỜNG HỢP 1: ĐANG ĐỨNG TRÊN ĐẤT ---
                if (character.getCurrentState() == Character.State.WALK) {
                    moveWithStepping(character, gravity, terrain, dt);
                } else {
                    // IDLE hoặc các trạng thái tĩnh khác trên mặt đất: luôn check xem còn đất không
                    snapToGround(character, terrain);
                }
                
                // Cập nhật góc nghiêng theo địa hình khi đứng trên đất
                //updateRotationWithTwoRays(character, terrain, dt);

            } else {
                // --- TRƯỜNG HỢP 2: ĐANG RƠI / TRÊN KHÔNG (FALLING) ---
                checkLanding(character, terrain);
                // Khi đang bay/rơi thì góc nghiêng về 0
                //character.setRotationAngle(0f);
            }
        }
    }

    public static void moveWithStepping(Character character, float gravity, Terrain terrain, float dt){
        Vector2 pos = character.getPosition();
        Vector2 vt = character.getVelocity();

        if (terrain.isSolid(pos.x, pos.y)){
            character.setGrounded(true);
        } else character.setGrounded(false);

        if (terrain.isSolid(pos.x + vt.x*dt, pos.y)) vt.x = 0f;
    } 
    // --- PHẦN 1: DI CHUYỂN VÀ LEO GỜ (STEP UP / DOWN) ---
    private static void moveWithStepping(Character character, Terrain terrain, float targetVx, float dt) {
        Vector2 pos = character.getPosition();
        Rectangle bounds = character.getBounds();
        
        float moveDeltaX = targetVx * dt;
        if (moveDeltaX == 0) return;

        float nextX = pos.x + moveDeltaX;
        float currentY = pos.y;
        float checkX = moveDeltaX > 0 ? (nextX + bounds.width) : nextX;

        // Nếu phía trước thoáng, di chuyển bình thường rồi snap xuống đất
        if (!terrain.isSolid(checkX, currentY + bounds.height / 2f)) {
            pos.x = nextX;
            snapToGround(character, terrain);
            return;
        }

        // Nếu vướng tường, thử tìm gờ để leo lên (Step Up)
        boolean canStepUp = false;
        float targetStepY = currentY;

        for (float step = 1f; step <= MAX_STEP_UP; step += 1f) {
            float testY = currentY + step;
            if (!terrain.isSolid(checkX, testY + bounds.height / 2f)) {
                if (terrain.isSolid(nextX + bounds.width / 2f, testY - 1f)) {
                    targetStepY = testY;
                    canStepUp = true;
                    break;
                }
            }
        }

        if (canStepUp) {
            pos.x = nextX;
            character.getVelocity().y = targetStepY;
            character.setGrounded(true);
        } else {
            character.setPos(character.getPosition()); // Tường quá cao, dừng lại
        }
    }

    private static void snapToGround(Character character, Terrain terrain) {
        Vector2 pos = character.getPosition();
        Rectangle bounds = character.getBounds();
        float footX = pos.x + bounds.width / 2f;
        
        float groundY = -1f;
        for (float y = pos.y; y >= pos.y - MAX_STEP_DOWN; y -= 1f) {
            if (terrain.isSolid(footX, y)) {
                groundY = y;
                break;
            }
        }

        if (groundY != -1f) {
            pos.y = groundY;
            character.setGrounded(true);
        } else {
            character.setGrounded(false); // Hụt chân -> Rơi
        }
    }
    public static void checkLanding(Character character, Terrain terrain) {
        Vector2 pos = character.getPosition();
        Rectangle bounds = character.getBounds();
        float footX = pos.x + bounds.width / 2f;
    
        // Kiểm tra xem vị trí chân hiện tại (hoặc sắp tới) có chạm đất chưa
        // character.getVelocity().y đang âm (rơi xuống)
        if (terrain.isSolid(footX, pos.y)) {
            // Đã chạm đất -> Khớp chân vào mặt đất và đổi trạng thái về Grounded
            snapToGround(character, terrain); 
        }
    }
    // --- PHẦN 2: TÍNH GÓC NGHIÊNG BẰNG 2 TIA CHÂN ---
    private static void updateRotationWithTwoRays(Character character, Terrain terrain, float dt) {
        if (!character.isGrounded()) {
            // Đang bay/rơi thì không nghiêng
            character.setRotationAngle(0f);
            return;
        }

        Rectangle bounds = character.getBounds();
        float margin = 4f;
        
        // Xác định vị trí 2 chân theo hướng mặt
        float leftFootX = character.isFacingRight() ? (bounds.x + margin) : (bounds.x + bounds.width - margin);
        float rightFootX = character.isFacingRight() ? (bounds.x + bounds.width - margin) : (bounds.x + margin);

        float baseY = bounds.y;
        float rayLength = 20f;

        // Bắn 2 tia tìm độ cao mặt đất dưới 2 chân
        float leftGroundY = scanRay(terrain, leftFootX, baseY, rayLength);
        float rightGroundY = scanRay(terrain, rightFootX, baseY, rayLength);

        float targetRotation = 0f;
        if (leftGroundY != -1f && rightGroundY != -1f) {
            float dx = rightFootX - leftFootX;
            float dy = rightGroundY - leftGroundY;
            targetRotation = (float) Math.toDegrees(Math.atan2(dy, dx));
            targetRotation = Math.max(-45f, Math.min(45f, targetRotation)); // Giới hạn góc
        }

        // Làm mượt góc xoay để tránh giật hình
        float currentRotation = character.getRotationAngle();
        float smoothedRotation = currentRotation + (targetRotation - currentRotation) * Math.min(1f, 15f * dt);
        character.setRotationAngle(smoothedRotation);
    }

    private static float scanRay(Terrain terrain, float x, float startY, float maxDist) {
        for (float y = startY + 5f; y >= startY - maxDist; y -= 1f) {
            if (terrain.isSolid(x, y)) return y;
        }
        return -1f;
    }
}

