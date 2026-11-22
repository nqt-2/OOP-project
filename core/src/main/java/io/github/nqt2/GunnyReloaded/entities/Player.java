package io.github.nqt2.GunnyReloaded.entities;

import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
<<<<<<< Updated upstream
import com.badlogic.gdx.graphics.g2d.TextureRegion;
=======
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
>>>>>>> Stashed changes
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
    private static final float CHARGE_SPEED = 50f; // Tốc độ chạy thanh lực (50% / giây -> 2s đầy 100%)

    // Vũ khí đang trang bị
    private Weapon currentWeapon;

    // Constructor mặc định cố định 64x64 và 1000 HP
    public Player(float x, float y) {
        super(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, DEFAULT_MAX_HP);
    }

    // Constructor cho phép tùy chỉnh lượng máu (nhưng vẫn khóa cứng kích thước 64x64)
    public Player(float x, float y, int maxHp) {
        super(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, maxHp);
    }

    @Override
<<<<<<< Updated upstream
    public void update(float dt, float gravity) {
        // Xử lý phím bấm trước khi Character cập nhật vị trí và reset velocity.x = 0
        handleInput(dt);
        super.update(dt, gravity);
    }

    public void handleInput(float dt) {
=======
    public void update(float dt, float gravity, Terrain t) {
        super.update(dt, gravity, t);
    }

    public void handleInput(float dt, int left, int right, int up, int down, boolean inTurn, Terrain terrain, List<Weapon> weaponList) {
>>>>>>> Stashed changes
        // RULE: Nếu đang FALLING, SHOOTING, HIT hoặc DEAD thì khóa toàn bộ phím điều khiển
        if (isInputLocked()) {
            isCharging = false;
            shootPower = 0f;
            return;
        }

<<<<<<< Updated upstream
        // 1. Xử lý nhấn giữ phím SPACE để gồng lực bắn
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            isCharging = true;
            // Đang gồng lực thì đứng im (chuyển về IDLE nếu trước đó đang WALK)
            move(0); 
            
            // Tăng lực bắn mượt theo dt (tối đa 100)
            shootPower = MathUtils.clamp(shootPower + CHARGE_SPEED * dt, 0f, 100f);
            
            // Nếu gồng chạm mốc 100% thì tự động nhả đạn (chuẩn cơ chế Gunny)
            if (shootPower >= 100f) {
                releaseShot();
            }
            return; // Đang giữ SPACE thì khóa di chuyển Trái/Phải và khóa chỉnh góc
=======
        // 1. Xử lý nhấn giữ phím SPACE để gồng lực bắn (chuẩn hóa 0f -> 100f)
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && inTurn) {
            isCharging = true;
            shootPower = MathUtils.clamp(shootPower + CHARGE_SPEED * dt, 0f, 100f);
            return; // Đang giữ SPACE thì khóa di chuyển, chỉnh góc và đổi vũ khí
>>>>>>> Stashed changes
        } 
        // Khi người chơi vừa nhả phím SPACE ra
        else if (isCharging) {
            releaseShot();
            return;
        }

        // 2. Xử lý đổi vũ khí bằng phím số 1..9 (chỉ khi đang trong lượt và không gồng lực)
        if (inTurn && weaponList != null && !weaponList.isEmpty()) {
            for (int i = 0; i < Math.min(weaponList.size(), 9); i++) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                    setWeapon(weaponList.get(i));
                    break;
                }
            }
        }

        // 3. Xử lý di chuyển Trái / Phải (Chỉ chạy khi không giữ SPACE)
        float speed = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            speed -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            speed += moveSpeed;
        }
<<<<<<< Updated upstream
        
        // Chỉ gọi move(speed) khi có bấm phím (nếu bấm đồng thời cả Trái & Phải thì speed = 0 -> đứng im)
=======
>>>>>>> Stashed changes
        if (speed != 0f) {
            move(speed);
        }

        // 3. Xử lý chỉnh góc bắn Lên / Xuống (nhân với dt để mượt ở mọi FPS)
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            changeAngle(angleSpeed * dt);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            changeAngle(-angleSpeed * dt);
        }
    }

<<<<<<< Updated upstream
=======
    // Overload mặc định dùng bộ phím WASD
    public void handleInput(float dt, boolean inTurn, Terrain terrain, List<Weapon> weaponList) {
        handleInput(dt, Input.Keys.A, Input.Keys.D, Input.Keys.W, Input.Keys.S, inTurn, terrain, weaponList);
    }

>>>>>>> Stashed changes
    // Thực hiện nhả đạn và chuyển sang trạng thái SHOOTING
    private void releaseShot() {
        isCharging = false;
        lastShotPower = shootPower;
        shootPower = 0f;
        
        // Gọi hàm shoot() của Character để khóa di chuyển và bật State.SHOOTING
        super.shoot();
        isReadyToShoot = true;
    }

<<<<<<< Updated upstream
    // ==================== CÁC HÀM BẮN ĐẠN (KHỚP VỚI 3 CONSTRUCTOR CỦA PROJECTILE) ====================

    /**
     * 1. Bắn đạn với thông số mặc định của Projectile (explosionRadius = 35, damage = 200)
     */
    public void shoot(float windForce, TextureRegion bulletTexture, List<Projectile> activeProjectiles) {
=======
    // ==================== HÀM BẮN ĐẠN QUA WEAPON ====================
    public List<Projectile> shoot(float windForce) {
>>>>>>> Stashed changes
        super.shoot();
        isReadyToShoot = false;

        if (currentWeapon == null) {
            lastShotPower = 0f;
            return Collections.emptyList();
        }

        Vector2 spawnPos = getBulletSpawnPosition();
        float actualAngle = getActualShootAngle();
<<<<<<< Updated upstream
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
=======
        float chargeRatio = lastShotPower / 100f;

        List<Projectile> projectiles = currentWeapon.fire(spawnPos, actualAngle, chargeRatio, windForce);
        lastShotPower = 0f;
        return projectiles;
>>>>>>> Stashed changes
    }

    // Hàm tiện ích: Lấy tọa độ điểm xuất phát của viên đạn (ở đầu nòng/ngoài hitbox nhân vật)
    public Vector2 getBulletSpawnPosition() {
        return new Vector2(
            position.x + PLAYER_WIDTH / 2f,
            position.y + PLAYER_HEIGHT / 2f
        );
<<<<<<< Updated upstream
=======
        float hitBoxRadius = (float) Math.sqrt(bounds.width * bounds.width + bounds.height * bounds.height) / 2f;
        sp.x += hitBoxRadius * (float) Math.cos(Math.toRadians(getActualShootAngle()));
        sp.y += hitBoxRadius * (float) Math.sin(Math.toRadians(getActualShootAngle()));

        return sp;
    }

    public void resetCharge() {
        isCharging = false;
        shootPower = 0f;
>>>>>>> Stashed changes
    }

    // ==================== GETTERS & SETTERS ====================
    public Weapon getCurrentWeapon() { return currentWeapon; }
    public void setWeapon(Weapon weapon) { this.currentWeapon = weapon; }

    public float getShootPower() { return shootPower; }
    public float getLastShotPower() { return lastShotPower; }
<<<<<<< Updated upstream
=======
    public void setLastShotPower(float power) { this.lastShotPower = power; }
>>>>>>> Stashed changes
    public boolean isCharging() { return isCharging; }
    public boolean isReadyToShoot() { return isReadyToShoot; }
}