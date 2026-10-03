package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.math.Vector2;


public class Projectile {
    // Vị trí & Động lực học
    private Vector2 position;
    private Vector2 velocity;

    // Các thông số Môi trường & Vật lý KHÔNG ĐỔI trong suốt vòng đời viên đạn
    private float gravity = -980f; // Trọng lực pixel/s^2
    private final float windForce;
    private float windEffectiveness = 1f; // Hệ số ăn gió của loại đạn này

    // Thông số chiến đấu
    private int explosionRadius = 35; // Bán kính đục hố
    private int damage = 200;

    // Trạng thái & Hiển thị
    private boolean isDestroyed = false;
    private float lifeTime = 7.0f;

    // Khai báo một biến tạm ở cấp độ Class (Field) để tái sử dụng, tránh tạo object mới mỗi frame
    private final Vector2 oldPos = new Vector2();

    public Projectile(float startX, float startY, float angleDeg, float power, float windForce) {
        this.position = new Vector2(startX, startY);
        this.windForce = windForce;

        // Chuyển Góc + Lực bắn thành Vector Vận tốc ban đầu
        float rad = (float) Math.toRadians(angleDeg);
        float vx = (float) (power*Math.cos(rad));
        float vy = (float) (power*Math.sin(rad));

        this.velocity = new Vector2(vx, vy);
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
    public void destroyProjectile(){
        isDestroyed = true;
    }
}
