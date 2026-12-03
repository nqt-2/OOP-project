package io.github.nqt2.GunnyReloaded.entities.base;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.nqt2.GunnyReloaded.world.Terrain;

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
    protected static final float HIT_ANIM_DURATION = 0.69f;
    protected static final float HIT_KNOCKBACK_SPEED = 40f; // Tốc độ giật lùi nhẹ khi trúng đạn
    protected static final float MAX_CLIMB = 12f;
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
    public final float ACTUAL_WIDTH_RATIO = 12/32f, ACTUAL_HEIGHT_RATIO = 28/32f;


    public Character(float startX, float startY, float width, float height, int maxHp, float maxStamina, TextureAtlas atlas) {
        if (atlas == null) throw new NullPointerException("[Character line 59] ngu, atlas null");

        this.position = new Vector2(startX, startY);
        this.velocity = new Vector2(0, 0);
        this.bounds = new Rectangle(startX, startY, width*ACTUAL_WIDTH_RATIO, height*ACTUAL_HEIGHT_RATIO);
        Rectangle.tmp.set(bounds);
        
        idleAnim = new Animation<TextureRegion>(0.36f, atlas.findRegions("IDLEv2"));
        walkAnim = new Animation<TextureRegion>(0.136f, atlas.findRegions("RUNv2"));
        fallAnim = new Animation<TextureRegion>(0.136f, atlas.findRegions("RUNv2"));
        shootAnim = new Animation<TextureRegion>(0.125f, atlas.findRegions("SHOOTINGv2"));
        hitAnim = new Animation<TextureRegion>(6.9f/2, atlas.findRegions("HITv3"));
        allAnim = atlas;

        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.maxStamina = maxStamina;
        currentStamina = maxStamina;
        this.currentState = State.IDLE;
        curFrame = idleAnim.getKeyFrame(stateTime, true);
        
    }

    public Character(float startX, float startY, float width, float height, int maxHp, String atlasPath){
        this(startX, startY, width, height, maxHp, 100, new TextureAtlas(atlasPath));
    }

    public void update(float dt, float gravity, Terrain terrain) {
        // Bắt buộc tăng stateTime ở mọi frame (kể cả khi DEAD để phát animation chết/biến mất)
        stateTime += dt;

        // RULE [DEAD]: Ngừng nhận mọi input, không cập nhật vị trí
        if (currentState == State.DEAD) {
            velocity.set(0, 0);
            return;
        }

        if (position.y < 36f){
            kill();
            return;
        }

        // RULE [FALLING]: Bắt buộc chuyển sang FALLING khi isGrounded == false (bị đục đất bên dưới)
        if (!isGrounded && currentState != State.HIT) {
            setCurrentState(State.FALLING);
            velocity.x -= 3.6*dt; //giam? dan` vt ngang khi đang rơi tự do
            velocity.y += gravity * dt;

            // Kiểm tra chạm đất
            if (terrain.isSolid(bounds)) {
                // Đẩy nhân vật lên khỏi bề mặt đất
                while (terrain.isSolid(position.x, position.y) && position.y < terrain.getMapHeight()) {
                    position.y += 1f;
                }
                if (velocity.y < 3.6f)velocity.y = 0f;
                //vx = 0f;
                isGrounded = true;
            }
        } else {
            Rectangle.tmp.setPosition(position.x + velocity.x*dt, position.y - 1);
            if (!terrain.isSolid(Rectangle.tmp)) {
                isGrounded = false;
            }
        }

        position.add(velocity.x * dt, velocity.y * dt);
        bounds.setPosition(position.x, position.y);

        // Xử lý trừ Stamina khi đang WALK trên mặt đất
        if (currentState == State.WALK && velocity.x != 0) {
            currentStamina = Math.max(0f, currentStamina - STAMINA_COST_PER_SEC * dt);
            if (currentStamina == 0f) {
                velocity.x = 0; // Hết thể lực thì dừng lại
            }
        }
        
        updateStateTransitions();

        // Reset vận tốc ngang sau mỗi frame (trừ khi HIT va` FALLING)
        if (isGrounded) {
            velocity.x = 0;
        }
    }

    /**
     * Quản lý việc tự động quay về trạng thái IDLE theo đúng quy tắc:
     */
    protected void updateStateTransitions() {
        if (currentState == State.DEAD){
            kill(); 
            return;
        }
        switch (currentState) {
            case IDLE:
                curFrame = idleAnim.getKeyFrame(stateTime, true);
                break;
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
                if (isGrounded) setCurrentState(State.IDLE);
                break;

            default:              
        }
    }

    // Hàm tiện ích: Lấy tọa độ điểm xuất phát của viên đạn (ở giữa tâm nhân vật 64x64)
    public Vector2 getBulletSpawnPosition() {
        Vector2 sp = new Vector2();
        bounds.getCenter(sp);
        float hitBoxRadius = (float)Math.sqrt(bounds.width*bounds.width + bounds.height*bounds.height)/2;
        sp.x += hitBoxRadius*(float)Math.cos(Math.toRadians(getActualShootAngle()));
        sp.y += hitBoxRadius*(float)Math.sin(Math.toRadians(getActualShootAngle()));

        return sp;

    }
    
    public void render(SpriteBatch batch, TextureRegion angle) {
        render(batch);

        batch.draw(
            angle,
            getBulletSpawnPosition().x, getBulletSpawnPosition().y, //x, y: giua~ player
            0, 5,//tam xoay giua~ day' hcn
            9540/101f, 10, //ti? le. kich' co~ anh?
            1f, 1f,//ko co gian~, ko lat.
            getActualShootAngle()
        );
    }

    public void render(SpriteBatch batch) {
        float scaleX = isFacingRight ? 1f : -1f;
        float w = bounds.width/ACTUAL_WIDTH_RATIO, h = bounds.height/ACTUAL_HEIGHT_RATIO;

        batch.draw(
            curFrame,
            position.x - scaleX*bounds.width, position.y,
            bounds.width / 2f, 0f, // Origin X, Y (Giữa chân)
            w, h,
            scaleX, 1f,            // Lật ảnh an toàn qua scaleX
            rotationAngle
        );

        //hitbox debug
        /*batch.draw(
            allAnim.findRegion("pixel"),
            bounds.x, bounds.y,
            bounds.width, bounds.height
        );*/

        if (currentState != State.DEAD) batch.draw(
            allAnim.findRegion("hp_bar"),
            position.x - bounds.width, position.y + h + 3,
            w*getPercentHpLeft(), 6
        );
    }

    // ==================== CÁC HÀM THAO TÁC (INPUT API) ====================

    /**
     * Kiểm tra xem nhân vật có đang bị khóa Input điều khiển hay không.
     * Phục vụ quy tắc của FALLING, SHOOTING, HIT, DEAD.
     */
    public boolean isInputLocked() {
        return 
            (!isGrounded)
            || currentState == State.SHOOTING 
            || currentState == State.HIT 
            || currentState == State.DEAD;
    }

    public void move(float speed, float dt, Terrain terrain) {
        // RULE: Khóa di chuyển khi đang FALLING, SHOOTING, HIT, DEAD hoặc không chạm đất
        if (isInputLocked()) return;

        int pivot = 0;
        if (speed < 0) {
            isFacingRight = false;
            pivot = -1;
        } else if (speed > 0) {
            isFacingRight = true;
            pivot = (int)bounds.width;
        }

        // RULE [WALK]: Chỉ chuyển sang WALK khi isGrounded == true và có input di chuyển (còn Stamina)
        if (currentStamina > 0) {
            float nextX = position.x + pivot;
            boolean canMove = false;
            int targetvY = 0;

        // Kiểm tra xem phía trước có bị vách núi chặn không
            if (terrain.isSolid(nextX, position.y)) {
            // Thử leo lên tối đa MAX_CLIMB pixel
                for (int climb = 1; climb <= MAX_CLIMB; climb++) {
                    if (!terrain.isSolid(nextX, position.y + climb)) {
                    targetvY += climb;
                    canMove = true;
                    break;
                    }
                }
            } else {
            // Đường bằng hoặc dốc xuống: dò xuống dưới để nhân vật bám sát mặt đất
                canMove = true;
                for (int drop = 0; drop < MAX_CLIMB; drop++) {
                    if (!terrain.isSolid(nextX, position.y - drop)) {
                        targetvY -= drop;
                        break;
                    }
                }
            }

            if (canMove) {
                velocity.x = speed;
                velocity.y = targetvY/dt;
            } else {
                velocity.y = 0f; 
            }
            setCurrentState(State.WALK);
        } else {
            this.velocity.x = 0;
            setCurrentState(State.IDLE);
        }
    }

    public void shoot() {
        // RULE: Không thể bắn khi đang rơi, đang bắn, bị thương hoặc đã chết
        if (isInputLocked()) return;

        this.velocity.x = 0;
        setCurrentState(State.SHOOTING);
    }

    public void changeAngle(float deltaAngle) {
        this.shootAngle = MathUtils.clamp(shootAngle + deltaAngle, -90f, 90f);
    }

    public void takeDamage(int damage) {
        if (currentState == State.DEAD) return;
        
        this.currentHp = Math.max(-1, this.currentHp - damage);
        
        if (this.currentHp <= 0) {
            // RULE [DEAD]: Đã hết máu (HP <= 0) -> Ngừng di chuyển, phát animation chết
            this.velocity.set(0, 0);
            kill();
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

        if (currentState == State.DEAD || currentState == State.HIT) return;

        if (!grounded) {
            // RULE [FALLING]: Bắt buộc chuyển sang FALLING ngay khi mất đất dưới chân
            //this.velocity.x = 0;
            if (velocity.y < -13.6f)setCurrentState(State.FALLING);
        } else if (wasInAir) {
            // Vừa tiếp đất từ trạng thái rơi -> dừng rơi và về IDLE
            this.velocity.y = 0;
            this.velocity.x = 0;
            setCurrentState(State.IDLE);
        }
    }

    public boolean confirmPosition(float dt){
        Vector2 oldPos = position;

        // Cập nhật vị trí và đồng bộ Hitbox
        position.add(velocity.x * dt, velocity.y * dt);
        bounds.setPosition(position.x, position.y);

        return oldPos.equals(position);
    }

    public void dispose(){
        if (allAnim != null) allAnim.dispose();
    }

    // Getters & Setters deo' can` giai thich
    public void setPos(float x, float y){
        position.x = x;
        position.y = y;
        bounds.setPosition(position.x, position.y);
    }

    public void setPos(Vector2 pos){
        position = pos;
        bounds.setPosition(position.x, position.y);
    }

    public Vector2 getPosition() { return position; }
    public Vector2 getVelocity() { return velocity; }
    public Rectangle getBounds() { return bounds; }
    public float getShootAngle() { return shootAngle; }

    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public float getPercentHpLeft() {
        return currentHp>0 ? currentHp/(float)maxHp : 0;
    }
    
    public float getCurrentStamina() { return currentStamina; }
    public float getMaxStamina() { return maxStamina; }
    public float getPercentStaminaLeft() {return currentStamina/maxStamina;}

    public boolean isGrounded() { return isGrounded; }

    public float getRotationAngle() { return rotationAngle; }
    public void setRotationAngle(float angle) { this.rotationAngle = angle; }

    //public boolean isFacingRight() { return isFacingRight; }
    //public void setFacingRight(boolean facingRight) { this.isFacingRight = facingRight; }
    
    public boolean isDead(){
        return currentState == State.DEAD;
    }
    public float getStateTime() { return stateTime; }
    public void kill(){
        currentState = State.DEAD;
        currentHp = -36;
        curFrame = allAnim.findRegion("DEADv2");
    }
}