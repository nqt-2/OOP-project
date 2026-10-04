package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.nqt2.GunnyReloaded.entities.base.Character;

public class Player extends Character {
    
    private final float moveSpeed = 100f;   // Tốc độ di chuyển
    private final float angleSpeed = 45f;   // Tốc độ quay góc (45 độ / giây)

    public Player(float x, float y, TextureRegion textureRegion) {
        
        // Gọi super truyền kích thước cố định 64x64 cho Người chơi
        super(x, y, 64, 64, 1000, textureRegion);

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