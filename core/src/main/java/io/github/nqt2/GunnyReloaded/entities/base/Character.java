package io.github.nqt2.GunnyReloaded.entities.base;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Character {
    // 1. Hệ thống Trạng thái chuẩn theo bảng thiết kế
    public enum State { 
        IDLE,     // Đứng yên trên đất, không thao tác
        WALK,     // Đang di chuyển trên đất
        FALLING,  // Đang rơi tự do (isGrounded == false)
        SHOOTING, // Đang thực hiện bắn (thay cho ATTACK cũ)
        HIT,      // Bị trúng đạn / Mất máu
        DEAD      // Đã hết máu (HP = 0)
    }
    protected State currentState = State.IDLE;
    protected float stateTime = 0f; // Bộ đếm thời gian để đồng bộ Animation

    // Thời gian chạy Animation mặc định (có thể tùy chỉnh theo bộ Sprite của bạn)
    protected static final float SHOOT_ANIM_DURATION = 0.5f;
    protected static final float HIT_ANIM_DURATION = 0.4f;
    protected static final float HIT_KNOCKBACK_SPEED = 40f; // Tốc độ giật lùi nhẹ khi trúng đạn

    // Hằng số vật lý cơ bản
    //protected static final float GRAVITY = -600f;
    protected static final float STAMINA_COST_PER_SEC = 20f;

    // Vị trí & Vật lý (Hitbox linh hoạt)
    protected Vector2 position;
    protected Vector2 velocity;
    protected Rectangle bounds;
    
    // Các biến trạng thái bổ sung
    protected boolean isGrounded = true; 
    protected float rotationAngle = 0f;     // Góc nghiêng của thân theo địa hình
    protected boolean isFacingRight = true; // Hướng mặt nhân vật

    // Thuộc tính Gunny
    protected int maxHp, currentHp;
    protected float maxStamina = 100f, currentStamina = 100f;
    protected float shootAngle = 30f; // Góc bắn tương đối so với thân (0 -> 90 độ)

    protected Animation<TextureRegion> idleAnim;
    protected Animation<TextureRegion> walkAnim;
    protected Animation<TextureRegion> fallAnim;
    protected Animation<TextureRegion> shootAnim;
    protected Animation<TextureRegion> hitAnim;
    protected TextureAtlas allAnim;
    protected TextureRegion curFrame;

    public Character(float startX, float startY, float width, float height, int maxHp, TextureAtlas atlas) {
        this.position = new Vector2(startX, startY);
        this.velocity = new Vector2(0, 0);
        this.bounds = new Rectangle(startX, startY, width, height);
        
        idleAnim = new Animation<TextureRegion>(0.5f, atlas.findRegions("IDLEv1"));
        walkAnim = new Animation<TextureRegion>(0.36f, atlas.findRegions("WALKv1"));
        fallAnim = new Animation<TextureRegion>(0.36f, atlas.findRegions("FALLINGv1"));
        shootAnim = new Animation<TextureRegion>(0.1f, atlas.findRegions("SHOOTINGv1"));
        hitAnim = new Animation<TextureRegion>(0.1f, atlas.findRegions("HITv1"));
        allAnim = atlas;

        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.currentState = State.IDLE;
    }

    public Character(float startX, float startY, float width, float height, int maxHp, String atlasPath){
        this(startX, startY, width, height, maxHp, new TextureAtlas(atlasPath));
    }

    public void update(float dt, float gravity) {
        // Bắt buộc tăng stateTime ở mọi frame (kể cả khi DEAD để phát animation chết/biến mất)
        stateTime += dt;

        // RULE [DEAD]: Ngừng nhận mọi input, không cập nhật vị trí
        if (currentState == State.DEAD) {
            velocity.set(0, 0);
            return;
        }

        // RULE [FALLING]: Bắt buộc chuyển sang FALLING khi isGrounded == false (bị đục đất bên dưới)
        if (!isGrounded) {
            if (currentState != State.FALLING) {
                setCurrentState(State.FALLING);
            }
            velocity.x = 0; // Khóa di chuyển ngang khi đang rơi tự do
            velocity.y += gravity * dt;
        } else if (velocity.y < 0) {
            velocity.y = 0;
        }

        // Xử lý trừ Stamina khi đang WALK trên mặt đất
        if (currentState == State.WALK && velocity.x != 0 && isGrounded) {
            currentStamina = Math.max(0f, currentStamina - STAMINA_COST_PER_SEC * dt);
            if (currentStamina == 0f) {
                velocity.x = 0; // Hết thể lực thì dừng lại
            }
        }

        // Cập nhật vị trí và đồng bộ Hitbox
        position.add(velocity.x * dt, velocity.y * dt);
        bounds.setPosition(position.x, position.y);
        
        // Kiểm tra và cập nhật chuyển đổi các trạng thái về IDLE
        updateStateTransitions();

        // Reset vận tốc ngang sau mỗi frame (trừ khi đang trong hiệu ứng giật lùi của HIT)
        if (currentState != State.HIT) {
            velocity.x = 0;
        }
    }

    /**
     * Quản lý việc tự động quay về trạng thái IDLE theo đúng quy tắc:
     */
    protected void updateStateTransitions() {
        if (!isGrounded || currentState == State.DEAD) return;

        switch (currentState) {
            case WALK:
                // Không thao tác di chuyển và đang đứng trên đất -> về IDLE
                curFrame = walkAnim.getKeyFrame(stateTime, true);
                if (velocity.x == 0) {
                    setCurrentState(State.IDLE);
                }
                break;

            case SHOOTING:
                // RULE [SHOOTING]: Chờ animation bắn kết thúc mới quay lại IDLE
                curFrame = shootAnim.getKeyFrame(stateTime, true);
                if (stateTime >= SHOOT_ANIM_DURATION) {
                    setCurrentState(State.IDLE);
                }
                break;

            case HIT:
                // RULE [HIT]: Chạy xong hiệu ứng giật lùi / ngửa người -> dừng lại và về IDLE
                curFrame = hitAnim.getKeyFrame(stateTime, true);
                if (stateTime >= HIT_ANIM_DURATION) {
                    velocity.x = 0;
                    setCurrentState(State.IDLE);
                }
                break;

            case FALLING:
                // Nếu đã chạm đất (isGrounded == true) -> thoát FALLING về IDLE
                curFrame = fallAnim.getKeyFrame(stateTime, true);
                setCurrentState(State.IDLE);
                break;

            default:
                curFrame = idleAnim.getKeyFrame(stateTime, true);
                break;
        }
    }
    
    public void render(SpriteBatch batch, TextureRegion angle) {
        render(batch);

        batch.draw(
            angle,
            position.x + bounds.width/2f, position.y + bounds.height/2f, //x, y: giua~ player
            0, 5,//tam xoay giua~ day' hcn
            21860/153, 10, //ti? le. kich' co~ anh?
            1f, 1f,//ko co gian~, ko lat.
            getActualShootAngle()
        );
    }

    public void render(SpriteBatch batch) {
        float scaleX = isFacingRight ? 1f : -1f;

        batch.draw(
            curFrame,
            position.x, position.y,
            bounds.width / 2f, 0f, // Origin X, Y (Giữa chân)
            bounds.width, bounds.height,
            scaleX, 1f,            // Lật ảnh an toàn qua scaleX
            rotationAngle
        );
    }

    // ==================== CÁC HÀM THAO TÁC (INPUT API) ====================

    /**
     * Kiểm tra xem nhân vật có đang bị khóa Input điều khiển hay không.
     * Phục vụ quy tắc của FALLING, SHOOTING, HIT, DEAD.
     */
    public boolean isInputLocked() {
        return !isGrounded 
            || currentState == State.FALLING 
            || currentState == State.SHOOTING 
            || currentState == State.HIT 
            || currentState == State.DEAD;
    }

    public void move(float speed) {
        // RULE: Khóa di chuyển khi đang FALLING, SHOOTING, HIT, DEAD hoặc không chạm đất
        if (isInputLocked()) return;

        // Nếu không có input tốc độ -> đưa về IDLE
        if (speed == 0) {
            this.velocity.x = 0;
            setCurrentState(State.IDLE);
            return;
        }

        // Xét hướng mặt ngay khi nhận lệnh di chuyển
        if (speed < 0) {
            isFacingRight = false;
        } else if (speed > 0) {
            isFacingRight = true;
        }

        // RULE [WALK]: Chỉ chuyển sang WALK khi isGrounded == true và có input di chuyển (còn Stamina)
        if (currentStamina > 0) {
            this.velocity.x = speed;
            setCurrentState(State.WALK);
        } else {
            this.velocity.x = 0;
            setCurrentState(State.IDLE);
        }
    }

    public void shoot() {
        // RULE: Không thể bắn khi đang rơi, đang bắn, bị thương hoặc đã chết
        if (isInputLocked()) return;

        // Dừng mọi chuyển động ngang và chuyển sang trạng thái SHOOTING
        this.velocity.x = 0;
        setCurrentState(State.SHOOTING);
    }

    public void changeAngle(float deltaAngle) {
        this.shootAngle = Math.max(-90, Math.min(180, this.shootAngle + deltaAngle));
    }

    public void takeDamage(int damage) {
        if (currentState == State.DEAD) return;
        
        this.currentHp = Math.max(0, this.currentHp - damage);
        
        if (this.currentHp <= 0) {
            // RULE [DEAD]: Đã hết máu (HP <= 0) -> Ngừng di chuyển, phát animation chết
            this.velocity.set(0, 0);
            setCurrentState(State.DEAD);
        } else {
            // RULE [HIT]: Bị trúng đạn -> Khóa input, chạy hiệu ứng giật lùi nhẹ ngược hướng mặt
            setCurrentState(State.HIT);
            if (isGrounded) {
                this.velocity.x = isFacingRight ? -HIT_KNOCKBACK_SPEED : HIT_KNOCKBACK_SPEED;
            }
        }
    }

    // Tính góc bắn thực tế trong không gian 2D
    public float getActualShootAngle() {
        return isFacingRight ? (rotationAngle + shootAngle) : (rotationAngle + 180f - shootAngle);
    }

    public void refillStamina() {
        this.currentStamina = this.maxStamina;
    }

    //set state va` reset stateTime
    public void setCurrentState(State newState) {
        if (this.currentState != newState) {
            this.currentState = newState;
            this.stateTime = 0f; // Reset thời gian để chạy frame đầu tiên của Animation mới
        }
    }

    // Đồng bộ trạng thái ngay khi hệ thống Collision báo nhân vật bị hổng chân hoặc chạm đất
    public void setGrounded(boolean grounded) {
        boolean wasInAir = !this.isGrounded;
        this.isGrounded = grounded;

        if (currentState == State.DEAD) return;

        if (!grounded) {
            // RULE [FALLING]: Bắt buộc chuyển sang FALLING ngay khi mất đất dưới chân
            this.velocity.x = 0;
            setCurrentState(State.FALLING);
        } else if (wasInAir) {
            // Vừa tiếp đất từ trạng thái rơi -> dừng rơi và về IDLE
            this.velocity.y = 0;
            this.velocity.x = 0;
            setCurrentState(State.IDLE);
        }
    }

    public void dispose(){
        if (allAnim != null) allAnim.dispose();
    }

    // Getters & Setters deo' can` giai thich
    public Vector2 getPosition() { return position; }
    public Vector2 getVelocity() { return velocity; }
    public Rectangle getBounds() { return bounds; }
    public float getShootAngle() { return shootAngle; }

    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    
    public float getCurrentStamina() { return currentStamina; }
    public float getMaxStamina() { return maxStamina; }

    public boolean isGrounded() { return isGrounded; }

    public float getRotationAngle() { return rotationAngle; }
    public void setRotationAngle(float angle) { this.rotationAngle = angle; }

    public boolean isFacingRight() { return isFacingRight; }
    public void setFacingRight(boolean facingRight) { this.isFacingRight = facingRight; }
    
    public State getCurrentState() { return currentState; }
    public float getStateTime() { return stateTime; }
    public void kill(){
        currentState = State.DEAD;
        curFrame = allAnim.findRegion("DEADv1");
    }
}