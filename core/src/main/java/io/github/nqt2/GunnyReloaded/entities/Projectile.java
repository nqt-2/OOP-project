package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;


public class Projectile {
    // Vị trí & Động lực học
    private Vector2 position;
    private Vector2 velocity;

    // Các thông số Môi trường & Vật lý KHÔNG ĐỔI trong suốt vòng đời viên đạn
    private float gravity = -980f; // Trọng lực pixel/s^2
    private final float windForce;
    private float windEffectiveness = 1f; // Hệ số ăn gió của loại đạn này

    // Thông số mac. dinh.
    private int explosionRadius = 35; // Bán kính đục hố
    private int damage = 200;
    protected float spinRot = 0;

    // Trạng thái & Hiển thị
    private boolean isDestroyed = false;
    private float lifeTime = 7.0f;
    private TextureRegion textureRegion; // Mượn ảnh từ AssetManager/Screen

    // Khai báo một biến tạm ở cấp độ Class (Field) để tái sử dụng, tránh tạo object mới mỗi frame
    private final Vector2 oldPos = new Vector2();

    // Khoi? tao. 1 projectile voi' damage, ban' kinh' no?, he. so' gio' tuy` chinh?
    public Projectile(float startX, float startY, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion) {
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

        this.textureRegion = textureRegion;

    }

    // Khoi? tao. 1 projectile voi' ban' kinh' no?, damage tuy` chinh?
    public Projectile(float startX, float startY, float angleDeg, float power, float windForce, int explosrad, int dmg, TextureRegion textureRegion) {
        this.position = new Vector2(startX, startY);
        this.windForce = windForce;

        // Chuyển Góc + Lực bắn thành Vector Vận tốc ban đầu
        float rad = (float) Math.toRadians(angleDeg);
        float vx = (float) (power*Math.cos(rad));
        float vy = (float) (power*Math.sin(rad));

        this.velocity = new Vector2(vx, vy);

        explosionRadius = explosrad;
        damage = dmg;

        this.textureRegion = textureRegion;

    }

    public Projectile(float startX, float startY, float angleDeg, float power, float windForce,  TextureRegion textureRegion) {
        this.position = new Vector2(startX, startY);
        this.windForce = windForce;

        // Chuyển Góc + Lực bắn thành Vector Vận tốc ban đầu
        float rad = (float) Math.toRadians(angleDeg);
        float vx = (float) (power*Math.cos(rad));
        float vy = (float) (power*Math.sin(rad));

        this.velocity = new Vector2(vx, vy);

        this.textureRegion = textureRegion;

    }
    
    public void update(float dt) {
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

        spinRot += spinSpeed*velocity.len();

        batch.draw(
        textureRegion,
        position.x - width / 2f,  // Đặt tâm đạn vào vị trí position.x
        position.y - height / 2f, // Đặt tâm đạn vào vị trí position.y
        width / 2f, height / 2f,  // Gốc xoay (Origin) nằm ở chính giữa viên đạn
        width, height,            // Kích thước hiển thị
        1f, 1f,                   // Tỉ lệ Co/Giãn (Scale)
        spinRot             // Góc xoay
        );
    }
    
    public void destroyProjectile(){
        isDestroyed = true;
    }

    // Getters
    public Vector2 getPosition() { return position; }
    public Vector2 getOldPos() { return oldPos; }
    public boolean isDestroyed() { return isDestroyed; }
    public int getExplosionRadius() { return explosionRadius; }
    public int getDamage() { return damage; }
}
