package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import io.github.nqt2.GunnyReloaded.entities.base.Character;

public class Player extends Character {
    
    private static final float PLAYER_WIDTH = 64f;
    private static final float PLAYER_HEIGHT = 64f;
    private static final int PLAYER_MAX_HP = 1000;

    private final float moveSpeed = 100f;   // Tốc độ di chuyển
    private final float angleSpeed = 45f;   // Tốc độ quay góc (45 độ / giây)

    public Player(float x, float y) {
        // Gọi super khớp với Character(float startX, float startY, float width, float height, int maxHp)
        super(x, y, PLAYER_WIDTH, PLAYER_HEIGHT, PLAYER_MAX_HP);
    }

    // Hoặc Constructor mở rộng nếu muốn tùy biến kích thước/máu từ bên ngoài
    public Player(float x, float y, float width, float height, int maxHp) {
        super(x, y, width, height, maxHp);
    }

    @Override
    public void update(float dt, float gravity) {
        // Xử lý phím bấm trước khi Character cập nhật vị trí và reset velocity.x = 0
        handleInput(dt);
        super.update(dt, gravity);
    }

    // Hàm đọc phím bấm riêng biệt của người chơi thật
    public void handleInput(float dt) {
        // 1. Xử lý di chuyển Trái / Phải
        float speed = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            speed -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            speed += moveSpeed;
        }
        if (speed != 0) {
            move(speed);
        }

        // 2. Xử lý chỉnh góc bắn (nhân với dt để quay mượt ở mọi FPS)
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            changeAngle(angleSpeed * dt);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            changeAngle(-angleSpeed * dt);
        }
    }
}