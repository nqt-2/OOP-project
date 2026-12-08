package io.github.nqt2.GunnyReloaded.entities;

import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import io.github.nqt2.GunnyReloaded.entities.base.Character;
import io.github.nqt2.GunnyReloaded.world.Terrain;

public class Player extends Character {
    
    // Kích thước cố định 64x64 cho Player
    public static final float PLAYER_WIDTH = 64f;
    public static final float PLAYER_HEIGHT = 64f;
    public static final int DEFAULT_MAX_HP = 1000;

    private final float moveSpeed = 100f;   // Tốc độ bò (100 pixels / giây)
    private final float angleSpeed = 45f;   // Tốc độ chỉnh góc (45 độ / giây)
    
    // Thuộc tính gồng lực bắn (SPACE) riêng của Player
    private float shootPower = 0f;          // Lực bắn từ 0 -> 100
    private float lastShotPower = 0f;       // Lưu lại lực bắn của phát vừa nhả phím
    private boolean isCharging = false;
    //private boolean isReadyToShoot = false; // Cờ báo cho GameWorld biết vừa nhả phím SPACE
    private static final float CHARGE_SPEED = 50f; // Tốc độ chạy thanh lực (50% / giây)

    // Vũ khí đang trang bị
    private Weapon currentWeapon;

    // Constructor mặc định cố định 64x64 và 1000 HP
    public Player(float x, float y, String atlasPath) {
        this(x, y, DEFAULT_MAX_HP, atlasPath);
    }

    public Player(float x, float y, int maxHP, String atlasPath){
        this(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, maxHP, atlasPath);
    }

    // Constructor cho phép tùy chỉnh lượng máu 
    public Player(float x, float y, float width, float height, int maxHP, TextureAtlas atlas) {
        super(x, y, width, height, maxHP, 100, atlas);        
    }

    public Player(float x, float y, float width, float height, int maxHP, String atlasPath) {
        super(x, y, width, height, maxHP, atlasPath);        
    }

    @Override
    public void update(float dt, float gravity, Terrain t) {
        
        super.update(dt, gravity, t);
    }

    public void handleInput(float dt, int left, int right, int up, int down, boolean inTurn, Terrain terrain, List<Weapon> weaponList) {
        // RULE: Nếu đang FALLING, SHOOTING, HIT hoặc DEAD thì khóa toàn bộ phím điều khiển
        if (isInputLocked()) {
            isCharging = false;
            shootPower = 0f;
            return;
        }

        // 1. Xử lý nhấn giữ phím SPACE để gồng lực bắn (0f -> 100f)
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && inTurn) {
            isCharging = true;

            // Tăng lực bắn mượt theo dt (tối đa 100)
            shootPower = MathUtils.clamp(shootPower + CHARGE_SPEED * dt, 0f, 100f);
            return; // Đang giữ SPACE thì khóa di chuyển, chỉnh góc và đổi vũ khí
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
                    weaponEquipSound.play(0.69f);
                    break;
                }
            }
        }

        // 3. Xử lý di chuyển Trái / Phải (Chỉ chạy khi không giữ SPACE)
        float speed = 0f;
        if (Gdx.input.isKeyPressed(left) && inTurn) {
            speed -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(right) && inTurn) {
            speed += moveSpeed;
        }
        // Chỉ gọi move(speed) khi có bấm phím (nếu bấm đồng thời cả Trái & Phải thì speed = 0 -> đứng im)
        if (speed != 0f) {
            move(speed, dt, terrain);
        }

        if (Gdx.input.isKeyPressed(up)) {
            changeAngle(angleSpeed * dt);
        }
        if (Gdx.input.isKeyPressed(down)) {
            changeAngle(-angleSpeed * dt);
        }
    }

    public void handleInput(float dt, boolean inTurn, Terrain terrain, List<Weapon> weaponList){
        handleInput(dt, Input.Keys.A, Input.Keys.D, Input.Keys.W, Input.Keys.S, inTurn, terrain, weaponList);
    }

    // Thực hiện nhả đạn và chuyển sang trạng thái SHOOTING
    private void releaseShot() {
        isCharging = false;
        lastShotPower = shootPower;
        shootPower = 0f;
        
        // Gọi hàm shoot() của Character để khóa di chuyển và bật State.SHOOTING
        super.shoot();
        //isReadyToShoot = true;
    }

    // ==================== HÀM BẮN ĐẠN QUA WEAPON ====================
    public List<Projectile> shoot(float windForce) {
        super.shoot();

        if (currentWeapon == null) {
            lastShotPower = 0f;
            return Collections.emptyList();
        }

        Vector2 spawnPos = getBulletSpawnPosition();
        float actualAngle = getActualShootAngle();
        float chargeRatio = lastShotPower / 100f;

        List<Projectile> projectiles = currentWeapon.fire(spawnPos, actualAngle, chargeRatio, windForce);
        lastShotPower = 0f;
        return projectiles;
    }

    public void resetCharge() {
        isCharging = false;
        shootPower = lastShotPower = 0f;
    }

    @Override 
    public void render(SpriteBatch batch){
        super.render(batch);
        if (currentState != State.DEAD) currentWeapon.draw(
            batch,
            position.x + bounds.width/2, position.y + bounds.height/3f,
            getActualShootAngle()
        );
    }

    // ==================== GETTERS CHO UI & GAMEWORLD ====================
    public Weapon getCurrentWeapon() { return currentWeapon; }
    public void setWeapon(Weapon weapon) { this.currentWeapon = weapon; }
    public float getShootPower() { return shootPower; }
    public float getLastShotPower() { return lastShotPower; }
    public void setLastShotPower(float chim) {lastShotPower = chim;}
    public boolean isCharging() { return isCharging; }
    //public boolean isReadyToShoot() { return isReadyToShoot; }
}