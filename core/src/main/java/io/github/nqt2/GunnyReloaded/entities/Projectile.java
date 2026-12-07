package io.github.nqt2.GunnyReloaded.entities;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;


public class Projectile{
    // Vị trí & Động lực học
    protected Vector2 position;
    protected Vector2 velocity;

    // Các thông số Môi trường & Vật lý KHÔNG ĐỔI trong suốt vòng đời viên đạn
    protected final float windForce;
    protected float windEffectiveness = 1f; // Hệ số ăn gió của loại đạn này

    // Thông số mac. dinh.
    protected int explosionRadius; // Bán kính đục hố
    protected int damage;
    protected float knockback;
    protected float spinRot = 0;

    // Trạng thái & Hiển thị
    protected boolean isDestroyed = false;
    protected float lifeTime = 7.0f;
    protected TextureRegion textureRegion;
    protected Explosion projBlast;

    protected boolean aerodynamic;

    // Khai báo một biến tạm ở cấp độ Class (Field) để tái sử dụng, tránh tạo object mới mỗi frame
    protected final Vector2 oldPos = new Vector2();

    // Khoi? tao. 1 projectile voi' all stat tuy` chinh?
    public Projectile(float startX, float startY, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion, boolean aer, float knockbackAmplifier, TextureRegion blastTexture){
        this.position = new Vector2(startX, startY);
        this.windForce = windForce;

        // Chuyển Góc + Lực bắn thành Vector Vận tốc ban đầu
        float rad = (float) Math.toRadians(angleDeg);
        float vx = (float) (power*Math.cos(rad));
        float vy = (float) (power*Math.sin(rad));

        this.velocity = new Vector2(vx, vy);


        this.windEffectiveness = windEffectiveness;
        explosionRadius = explosrad;
        damage = dmg;
        aerodynamic = aer;
        this.textureRegion = textureRegion;
        knockback = knockbackAmplifier;
        projBlast = new Explosion(blastTexture);
    }

    public Projectile(float startX, float startY, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion, boolean aer, TextureRegion bt){
        this(startX, startY, angleDeg, power, windForce, windEffectiveness, explosrad, dmg, textureRegion, aer,
            dmg*0.00369f, bt);
    }

    // Khoi? tao. 1 projectile voi' ban' kinh' no?, damage tuy` chinh?, ko anh? huong? gio'
    public Projectile(float startX, float startY, float angleDeg, float power, float windForce, int explosrad, int dmg, TextureRegion textureRegion) {
        this(startX, startY, angleDeg, power, windForce,0 ,explosrad, dmg, textureRegion, false, textureRegion);
    }

    public Projectile(float startX, float startY, float angleDeg, float power, float windForce,  TextureRegion textureRegion) {
        this(startX, startY, angleDeg, power, windForce, 36, 69, textureRegion);
    }

    public Projectile(Vector2 spawnPos, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion){
        this(spawnPos.x, spawnPos.y, angleDeg, power, windForce, windEffectiveness, explosrad, dmg, textureRegion, false, textureRegion);
    }
    
    public void update(float dt, float gravity) {
        if(isDestroyed) return;

        lifeTime -= dt; 
        if (lifeTime <= 0) {
            destroyProjectile(); // Biến mất do quá thời gian
            return;
        }

        // 1. Lưu vị trí cũ trước khi nhích
        oldPos.set(position);

        // 2. Tính toán Gia tốc & Vận tốc mới
        velocity.x += windForce * windEffectiveness * dt;
        velocity.y += gravity * dt;

        // 3. Nhích vị trí mới
        position.x += velocity.x * dt;
        position.y += velocity.y * dt;
    }

    public Vector2 getKnockback(Vector2 v){
        v.sub(position);
        float amplifier = (explosionRadius - v.len())*knockback;
        v.x *= amplifier*1.3f;
        v.y *= amplifier;
        if(v.angleDeg() > 225f && v.angleDeg() < 315f)v.setZero();
        return v;
    }

    public void render(SpriteBatch batch) {
        //dan. aerodynamic
        if (isDestroyed || textureRegion == null) return;

        float width = 16f;  // Chiều rộng viên đạn
        float height = 16f; // Chiều cao viên đạn

        // Tính góc xoay (độ) của viên đạn dựa trên vector vận tốc hiện tại
        float rotation = velocity.angleDeg(); 

        // Vẽ đạn có tâm nằm đúng tại vị trí (position.x, position.y) và xoay theo hướng bay
        batch.draw(
        textureRegion,
        position.x - width / 2f,  // Đặt tâm đạn vào vị trí position.x
        position.y - height / 2f, // Đặt tâm đạn vào vị trí position.y
        width / 2f, height / 2f,  // Gốc xoay (Origin) nằm ở chính giữa viên đạn
        width, height,            // Kích thước hiển thị
        1f, 1f,                   // Tỉ lệ Co/Giãn (Scale)
        rotation                  // Góc xoay
        );
    }

    public void render(SpriteBatch batch, float spinSpeed, float width, float height) {
        //dan. xoay
        //spinSpeed: toc' do. goc' (do mixi/frame), am: clockwise, duong: counter-clockwise
        if (isDestroyed || textureRegion == null) return;

        if (!aerodynamic) spinRot += spinSpeed*velocity.len();

        batch.draw(
        textureRegion,
        position.x - width / 2f,  // Đặt tâm đạn vào vị trí position.x
        position.y - height / 2f, // Đặt tâm đạn vào vị trí position.y
        width / 2f, height / 2f,  // Gốc xoay (Origin) nằm ở chính giữa viên đạn
        width, height,            // Kích thước hiển thị
        1f, 1f,                   // Tỉ lệ Co/Giãn (Scale)
        aerodynamic ? velocity.angleDeg() : spinRot             // Góc xoay
        );
    }

    public void render(SpriteBatch batch, float spin){
        render(batch, spin, textureRegion.getRegionWidth()*2, textureRegion.getRegionHeight()*2);
    }
    
    public void destroyProjectile(){
        isDestroyed = true;
    }

    public void destroyProjectile(Stage stage, List<Projectile> activeProjs){
        isDestroyed = true;
        if (stage == null) return;
        projBlast.explode(position.x, position.y, explosionRadius);
        stage.addActor(projBlast);
    }

    // Getters
    public Rectangle getBlastHitbox() {return projBlast.blast;}
    public Vector2 getPosition() { return position; }
    public Vector2 getOldPos() { return oldPos; }
    public boolean isDestroyed() { return isDestroyed; }
    public int getExplosionRadius() { return explosionRadius; }
    public int getDamage() { return damage; }
}
