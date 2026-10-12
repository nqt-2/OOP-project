package io.github.nqt2.GunnyReloaded.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;

public class Terrain {
    private Pixmap pixmap;
    private Texture terrainTexture;
    private Texture backgroundTexture;
    private int mapWidth;
    private int mapHeight;
    private boolean[][] collisionMask;

    public Terrain(String mapAssetPath, String backgroundAssetPath) {
        // 1. Khởi tạo ảnh địa hình và thông số kích thước
        this.pixmap = new Pixmap(Gdx.files.internal(mapAssetPath));
        this.mapWidth = pixmap.getWidth();
        this.mapHeight = pixmap.getHeight();
        this.terrainTexture = new Texture(pixmap);
        
        // 2. Khởi tạo ảnh nền phía sau
        this.backgroundTexture = new Texture(Gdx.files.internal(backgroundAssetPath));
        
        // 3. Tạo collision mask ban đầu
        generateCollisionMask();
    }

    // Kiểm tra va chạm cực nhanh bằng mảng boolean thay vì đọc Pixmap trực tiếp
    public boolean isSolid(float x, float y){
        int px = (int)x;
        // Chuyển đổi hệ tọa độ Y nếu game tính gốc (0,0) ở góc dưới-trái
        int py = mapHeight - 1 - (int) y;

        if (px < 0 || px >= mapWidth || py < 0 || py >= mapHeight) {
            return false;
        }
        return collisionMask[px][py];
    }

    public void render(SpriteBatch batch) {
        // 1. Vẽ nền phía sau cùng
        batch.draw(backgroundTexture, 0, 0, mapWidth, mapHeight);

        // 2. Vẽ địa hình đè lên (Những chỗ Alpha = 0 sẽ nhìn xuyên ra Background)
        batch.draw(terrainTexture, 0, 0, mapWidth, mapHeight);
    }

    public void render(SpriteBatch batch, int screenWidth, int screenHeight){
        batch.draw(backgroundTexture, 0, 0, mapWidth, mapHeight, 0, 0, screenWidth, screenHeight, false, false);
        batch.draw(terrainTexture, 0, 0, mapWidth, mapHeight, 0, 0, screenWidth, screenHeight, false, false);
        
    }

    //Khởi tạo mảng va chạm ban đầu (Chỉ chạy 1 lần khi load map)
    public void generateCollisionMask(){
        collisionMask = new boolean[mapWidth][mapHeight];

        for(int i = 0; i < mapWidth; i++){
            for(int j = 0; j < mapHeight; j++){
                int pixelColor = pixmap.getPixel(i, j);
                int alpha = pixelColor & 0xFF; // Lấy kênh Alpha (8 bit thấp)
                // Nếu alpha > 0 (không trong suốt) thì coi là có đất cứng (địa hình)
                collisionMask[i][j] = (alpha > 0);
            }
        }
    }

    /**
     * Hàm phá hủy địa hình (tạo hố nổ hình tròn giống Gunny)
     * Đã tối ưu hóa thuật toán Bounding Box và cơ chế Blending phần cứng.
     */
    
    public void destroyTerrain(float gameX, float gameY, int radius) {
        // Chuyển tâm nổ sang hệ tọa độ của Pixmap
        int centerX = (int) gameX;
        int centerY = mapHeight - 1 - (int) gameY;

        // Xác định vùng hình vuông bao quanh hố nổ (Bounding Box) để giới hạn tính toán
        int startX = Math.max(0, centerX - radius);
        int endX = Math.min(mapWidth - 1, centerX + radius);
        int startY = Math.max(0, centerY - radius);
        int endY = Math.min(mapHeight - 1, centerY + radius);

        int radiusSq = radius * radius; // Dùng bình phương bán kính để tối ưu phép tính khoảng cách
        boolean terrainChanged = false;

        // TỐI ƯU CPU: Tắt hòa trộn trên Pixmap TRƯỚC KHI xử lý mảng dữ liệu
        pixmap.setBlending(Pixmap.Blending.None);

        // 1. Quét qua vùng hộp bao quanh để xóa pixel trên Pixmap và cập nhật Mask
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                // Công thức tính khoảng cách từ pixel hiện tại tới tâm nổ
                int dx = x - centerX;
                int dy = y - centerY;
                
                // Nếu điểm nằm trong hình tròn nổ
                if ((dx * dx + dy * dy) <= radiusSq) {
                    if (collisionMask[x][y]) { // Chỉ xử lý nếu ô này đang có đất
                        // Xóa pixel trên Pixmap (đặt màu về hoàn toàn trong suốt)
                        pixmap.drawPixel(x, y, 0x00000000); 
                        
                        // Cập nhật mask va chạm thành rỗng
                        collisionMask[x][y] = false;
                        terrainChanged = true;
                    }
                }
            }
        }

        // Khôi phục lại trạng thái trộn mặc định cho Pixmap
        pixmap.setBlending(Pixmap.Blending.SourceOver);

        // 2. TỐI ƯU GPU: Đồng bộ dữ liệu hình ảnh lên Card đồ họa
        if (terrainChanged) {
            // Chỉ giữ lại duy nhất dòng này để nạp dữ liệu pixel đã đục lỗ lên GPU
            terrainTexture.draw(pixmap, 0, 0); 
        }
    }
    
    public void dispose(){
        if (pixmap != null) pixmap.dispose();
        if (terrainTexture != null) terrainTexture.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        Gdx.app.log("Terrain", "Terrain disposed!");
    }
}
