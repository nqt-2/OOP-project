package io.github.nqt2.GunnyReloaded.entities.base;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Character {
    // Trạng thái hành động
    //public enum State { IDLE, WALK, ATTACK, HIT, DEAD }
    //protected State currentState = State.IDLE;

    // Vị trí & Vật lý (Hitbox linh hoạt)
    protected Vector2 position;
    protected Vector2 velocity;
    protected Rectangle bounds; // Hitbox của từng nhân vật
    //protected boolean isFacingRight = true;
    //protected boolean isGrounded = false;

    // Thuộc tính Gunny
    protected int maxHp, currentHp;
    //protected int maxStamina, currentStamina;
    protected float shootAngle = 30f; 

    // Constructor nhận width và height linh hoạt để định hình Hitbox khác nhau
    public Character(float startX, float startY, float width, float height, int maxHp) {
        this.position = new Vector2(startX, startY);
        this.velocity = new Vector2(0, 0);
        this.bounds = new Rectangle(startX, startY, width, height); // Hitbox tùy biến ở đây
        
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        //this.maxStamina = 100;
        //this.currentStamina = maxStamina;
    }

    public void update(float dt, float gravity) {
        // Áp dụng trọng lực nếu rơi tự do do đất bị đục
        //if (!isGrounded) {
        //    velocity.y += gravity * dt;
        //} else {
        //    velocity.y = 0;
        //}

        // Cập nhật vị trí dựa trên vận tốc frame-rate
        position.add(velocity.x * dt, velocity.y * dt);
        bounds.setPosition(position.x, position.y); // Đồng bộ vị trí Hitbox

        velocity.x = 0; // Ma sát dừng lại
    }

    
        // Xử lý lật mặt Trái/Phải dựa trên hướng di chuyển
        //if (velocity.x < 0 && isFacingRight) {
        //    textureRegion.flip(true, false);
        //    isFacingRight = false;
        //} else if (velocity.x > 0 && !isFacingRight) {
        //    textureRegion.flip(true, false);
        //    isFacingRight = true;
        //}
    
    // Cách 1: Truyền frame ảnh động trực tiếp vào render
    public void render(SpriteBatch batch, TextureRegion currentFrame) {
        batch.draw(currentFrame, position.x, position.y, bounds.width, bounds.height);
    }

    // Cách 2: Hoặc Character tự quản lý các tập Animation
    //public void render(SpriteBatch batch, float stateTime) {
    //    TextureRegion currentFrame = getAnimationForState(currentState).getKeyFrame(stateTime, true);
    //    batch.draw(currentFrame, position.x, position.y, bounds.width, bounds.height);
    //}

    // Các hàm tương tác API chung
    public void move(float speed) {
        /*
        if (currentStamina > 0) {
            this.velocity.x = speed;
            this.currentState = State.WALK;
            this.currentStamina -= 1;
        } else {
            this.currentState = State.IDLE;
        }
        */
        this.velocity.x = speed;
    }

    // Nhận deltaAngle đã nhân dt ở Player để góc quay mượt đều mọi FPS
    public void changeAngle(float deltaAngle) {
        this.shootAngle = Math.max(0, Math.min(180, this.shootAngle + deltaAngle));
    }

    public void takeDamage(int damage) {
        this.currentHp = Math.max(0, this.currentHp - damage);
        //if (this.currentHp == 0) currentState = State.DEAD;
    }

    // Getters & Setters cho việc check va chạm đạn/đất ngoài GameWorld
    public Vector2 getPosition() { return position; }
    public Rectangle getBounds() { return bounds; }
    public float getShootAngle() { return shootAngle; }
    //public void setGrounded(boolean grounded) { this.isGrounded = grounded; }
}
