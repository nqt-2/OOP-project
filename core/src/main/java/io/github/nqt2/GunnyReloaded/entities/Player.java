package io.github.nqt2.GunnyReloaded.entities;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import io.github.nqt2.GunnyReloaded.entities.base.Character;

public class Player extends Character {
    
    // Kích thước cố định 64x64 cho Player
    public static final float PLAYER_WIDTH = 64f;
    public static final float PLAYER_HEIGHT = 64f;
    public static final int DEFAULT_MAX_HP = 1000;

    // Hệ số quy đổi lực bắn (0 -> 100) sang vận tốc thực tế (ví dụ 100 lực * 10 = 1000 pixel/s)
    // Vì gravity của Projectile là -980f khá nặng, cần nhân hệ số này để đạn bay đủ xa
    public static final float POWER_MULTIPLIER = 10f;

    private final float moveSpeed = 100f;   // Tốc độ bò (100 pixels / giây)
    private final float angleSpeed = 45f;   // Tốc độ chỉnh góc (45 độ / giây)
    
    // Thuộc tính gồng lực bắn (SPACE) riêng của Player
    private float shootPower = 0f;          // Lực bắn từ 0 -> 100
    private float lastShotPower = 0f;       // Lưu lại lực bắn của phát vừa nhả phím
    private boolean isCharging = false;
    private boolean isReadyToShoot = false; // Cờ báo cho GameWorld biết vừa nhả phím SPACE
    private static final float CHARGE_SPEED = 50f; // Tốc độ chạy thanh lực (50% / giây)

    // Constructor mặc định cố định 64x64 và 1000 HP
    public Player(float x, float y, String atlasPath) {
        this(x, y, DEFAULT_MAX_HP, atlasPath);
    }

    public Player(float x, float y, int maxHP, String atlasPath){
        this(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, maxHP, atlasPath);
    }

    // Constructor cho phép tùy chỉnh lượng máu 
    public Player(float x, float y, float width, float height, int maxHP, TextureAtlas atlas) {
        super(x, y, width, height, maxHP, atlas);        
    }

    public Player(float x, float y, float width, float height, int maxHP, String atlasPath) {
        super(x, y, width, height, maxHP, atlasPath);        
    }

    @Override
    public void update(float dt, float gravity) {
        
        super.update(dt, gravity);
    }

    public void handleInput(float dt, int left, int right, int up, int down, boolean inTurn) {
        // RULE: Nếu đang FALLING, SHOOTING, HIT hoặc DEAD thì khóa toàn bộ phím điều khiển
        if (isInputLocked()) {
            isCharging = false;
            shootPower = 0f;
            return;
        }

        // 1. Xử lý nhấn giữ phím SPACE để gồng lực bắn
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && inTurn) {
            isCharging = true;
            // Đang gồng lực thì đứng im (chuyển về IDLE nếu trước đó đang WALK)
            move(0); 
            
            // Tăng lực bắn mượt theo dt (tối đa 100)
            shootPower = MathUtils.clamp(shootPower + (CHARGE_SPEED * dt) * 9.69f, 0f, 969f);
            
            // Nếu gồng chạm mốc 100% thì tự động nhả đạn (chuẩn cơ chế Gunny)
            /*if (shootPower >= 100f) {
                releaseShot();
            }*/
            return; // Đang giữ SPACE thì khóa di chuyển Trái/Phải và khóa chỉnh góc
        } 
        // Khi người chơi vừa nhả phím SPACE ra
        else if (isCharging) {
            releaseShot();
            return;
        }

        // 2. Xử lý di chuyển Trái / Phải (Chỉ chạy khi không giữ SPACE)
        float speed = 0f;
        if (Gdx.input.isKeyPressed(left) && inTurn) {
            speed -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(right) && inTurn) {
            speed += moveSpeed;
        }
        
        // Chỉ gọi move(speed) khi có bấm phím (nếu bấm đồng thời cả Trái & Phải thì speed = 0 -> đứng im)
        if (speed != 0f) {
            move(speed);
        }

        // 3. Xử lý chỉnh góc bắn Lên / Xuống (nhân với dt để mượt ở mọi FPS)
        if (Gdx.input.isKeyPressed(up)) {
            changeAngle(angleSpeed * dt);
        }
        if (Gdx.input.isKeyPressed(down)) {
            changeAngle(-angleSpeed * dt);
        }
    }

    public void handleInput(float dt, boolean inTurn){
        handleInput(dt, Input.Keys.A, Input.Keys.D, Input.Keys.W, Input.Keys.S, inTurn);
    }

    // Thực hiện nhả đạn và chuyển sang trạng thái SHOOTING
    private void releaseShot() {
        isCharging = false;
        lastShotPower = shootPower;
        shootPower = 0f;
        
        // Gọi hàm shoot() của Character để khóa di chuyển và bật State.SHOOTING
        super.shoot();
        isReadyToShoot = true;
    }

    // ==================== CÁC HÀM BẮN ĐẠN (KHỚP VỚI 3 CONSTRUCTOR CỦA PROJECTILE) ====================

    /**
     * 1. Bắn đạn với thông số mặc định của Projectile (explosionRadius = 35, damage = 200)
     */
    public void shoot(float windForce, TextureRegion bulletTexture, List<Projectile> activeProjectiles) {
        super.shoot();
        isReadyToShoot = false;

        Vector2 spawnPos = getBulletSpawnPosition();
        float actualAngle = getActualShootAngle();
        float actualPower = lastShotPower * POWER_MULTIPLIER;

        Projectile p = new Projectile(
            spawnPos.x, 
            spawnPos.y, 
            actualAngle, 
            actualPower, 
            windForce, 
            bulletTexture
        );
        activeProjectiles.add(p);
    }

    /**
     * 2. Bắn đạn với bán kính nổ (explosrad) và sát thương (dmg) tùy chỉnh
     */
    public void shoot(float windForce, int explosrad, int dmg, TextureRegion bulletTexture, List<Projectile> activeProjectiles) {
        super.shoot();
        isReadyToShoot = false;

        Vector2 spawnPos = getBulletSpawnPosition();
        float actualAngle = getActualShootAngle();
        float actualPower = lastShotPower * POWER_MULTIPLIER;

        Projectile p = new Projectile(
            spawnPos.x, 
            spawnPos.y, 
            actualAngle, 
            actualPower, 
            windForce, 
            explosrad, 
            dmg, 
            bulletTexture
        );
        activeProjectiles.add(p);
    }

    /**
     * 3. Bắn đạn tùy chỉnh đầy đủ: hệ số ăn gió (windEffectiveness), bán kính nổ (explosrad), sát thương (dmg)
     */
    public void shoot(float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion bulletTexture, List<Projectile> activeProjectiles) {
        super.shoot();
        isReadyToShoot = false;

        Vector2 spawnPos = getBulletSpawnPosition();
        float actualAngle = getActualShootAngle();
        float actualPower = lastShotPower * POWER_MULTIPLIER;

        Projectile p = new Projectile(
            spawnPos.x, 
            spawnPos.y, 
            actualAngle, 
            actualPower, 
            windForce, 
            windEffectiveness, 
            explosrad, 
            dmg, 
            bulletTexture
        );
        activeProjectiles.add(p);
    }

    // Hàm tiện ích: Lấy tọa độ điểm xuất phát của viên đạn (ở giữa tâm nhân vật 64x64)
    public Vector2 getBulletSpawnPosition() {
        return new Vector2(
            position.x + PLAYER_WIDTH / 2f,
            position.y + PLAYER_HEIGHT / 2f
        );
    }

    // ==================== GETTERS CHO UI & GAMEWORLD ====================
    public float getShootPower() { return shootPower; }
    public float getLastShotPower() { return lastShotPower; }
    public void setLastShotPower(float chim) {lastShotPower = chim;}
    public boolean isCharging() { return isCharging; }
    public boolean isReadyToShoot() { return isReadyToShoot; }
}