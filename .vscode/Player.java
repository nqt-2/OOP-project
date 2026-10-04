import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Player {
    private float x, y;
    private float width, height;
    private float speed;
    private int health;
    private Texture texture; // Hình ảnh nhân vật trong LibGDX
    private Rectangle bounds; // Hỗ trợ kiểm tra va chạm

    public Player(float x, float y, float width, float height, float speed, int health, String texturePath) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.health = health;
        
        // Load hình ảnh trong LibGDX
        this.texture = new Texture(Gdx.files.internal(texturePath));
        this.bounds = new Rectangle(x, y, width, height);
    }

    // Xử lý di chuyển theo frame-rate của LibGDX
    public void update(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            x -= speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            x += speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            y += speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            y -= speed * delta;
        }

        // Cập nhật lại tọa độ cho khung va chạm
        bounds.setPosition(x, y);
    }

    // Vẽ nhân vật bằng SpriteBatch của LibGDX
    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
    }

    // Giải phóng bộ nhớ khi không dùng nữa
    public void dispose() {
        texture.dispose();
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public int getHealth() { return health; }
    public void takeDamage(int dmg) { this.health -= dmg; }
}