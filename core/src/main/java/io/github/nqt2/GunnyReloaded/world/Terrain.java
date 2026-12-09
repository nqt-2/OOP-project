package io.github.nqt2.GunnyReloaded.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.Gdx;

public class Terrain {
    private Pixmap pixmap;
    private Texture terrainTexture;
    private Pixmap decorPixmap;
    private Texture decorTexture;
    private Texture backgroundTexture;
    private int mapWidth;
    private int mapHeight;
    private boolean[][] collisionMask;
    private boolean[][] decorMask;

    public Terrain(String mapAssetPath, String backgroundAssetPath) {
        this(mapAssetPath, null, backgroundAssetPath);
    }

    public Terrain(Pixmap map, Pixmap decor, Texture background){
        this.pixmap = map;
        this.pixmap.setBlending(Pixmap.Blending.None);
        this.mapWidth = pixmap.getWidth();
        this.mapHeight = pixmap.getHeight();
        this.terrainTexture = new Texture(pixmap);

        // 2. Khởi tạo ảnh trang trí (nếu có)
        if (decor != null) {
            this.decorPixmap = decor;
            this.decorPixmap.setBlending(Pixmap.Blending.None);
            this.decorTexture = new Texture(decorPixmap);
        }
        
        // 3. Khởi tạo ảnh nền phía sau
        this.backgroundTexture = background;
        
        // 4. Tạo collision mask ban đầu
        generateCollisionMask();
    }

    public Terrain(String mapAssetPath, String decorAssetPath, String backgroundAssetPath) {
        // 1. Khởi tạo ảnh địa hình và thông số kích thước
        this.pixmap = new Pixmap(Gdx.files.internal(mapAssetPath));
        this.pixmap.setBlending(Pixmap.Blending.None);
        this.mapWidth = pixmap.getWidth();
        this.mapHeight = pixmap.getHeight();
        this.terrainTexture = new Texture(pixmap);

        // 2. Khởi tạo ảnh trang trí (nếu có)
        if (decorAssetPath != null) {
            this.decorPixmap = new Pixmap(Gdx.files.internal(decorAssetPath));
            this.decorPixmap.setBlending(Pixmap.Blending.None);
            this.decorTexture = new Texture(decorPixmap);
        }
        
        // 3. Khởi tạo ảnh nền phía sau
        this.backgroundTexture = new Texture(Gdx.files.internal(backgroundAssetPath));
        
        // 4. Tạo collision mask ban đầu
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

    public boolean isSolid(Rectangle bound){
        int px = (int)bound.x, rightX = px + (int)bound.width + 1, py = mapHeight - 1 - (int)bound.y;
        if (rightX < 0 || px >= mapWidth || py < 0 || py >= mapHeight) {
            return false;
        }
        for (; px<rightX; px++){
            if (px<0) continue;
            if (px >= mapWidth) return false;
            if (collisionMask[px][py]) return true;
        }
        return false;
    }

    public void render(SpriteBatch batch) {
        // 1. Vẽ nền phía sau cùng
        batch.draw(backgroundTexture, 0, 0, mapWidth, mapHeight + 169);

        // 2. Vẽ địa hình đè lên (Những chỗ Alpha = 0 sẽ nhìn xuyên ra Background)
        batch.draw(terrainTexture, 0, 0, mapWidth, mapHeight);

        // 3. Vẽ lớp vật trang trí đè lên địa hình (nằm dưới nhân vật và đạn)
        if (decorTexture != null) {
            batch.draw(decorTexture, 0, 0, mapWidth, mapHeight);
        }
    }

    public void render(SpriteBatch batch, int screenWidth, int screenHeight){
        batch.draw(backgroundTexture, 0, 0, screenWidth, screenHeight);
        batch.draw(terrainTexture, 0, 0, mapWidth, mapHeight);
        if (decorTexture != null) {
            batch.draw(decorTexture, 0, 0, mapWidth, mapHeight);
        }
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

        if (decorPixmap != null) {
            decorMask = new boolean[mapWidth][mapHeight];
            for (int i = 0; i < mapWidth; i++) {
                for (int j = 0; j < mapHeight; j++) {
                    int alpha = decorPixmap.getPixel(i, j) & 0xFF;
                    decorMask[i][j] = (alpha > 0);
                }
            }
        }
    }

    /**
     * Hàm phá hủy địa hình (tạo hố nổ hình tròn giống Gunny)
     * @param gameX Tọa độ X tâm nổ trong thế giới game
     * @param gameY Tọa độ Y tâm nổ trong thế giới game
     * @param radius Bán kính vụ nổ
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
                        pixmap.setBlending(Pixmap.Blending.None); // Tắt chế độ hòa trộn để đè đứt đuôi màu cũ
                        pixmap.drawPixel(x, y, 0x00000000); 
                        
                        // Cập nhật mask va chạm thành rỗng
                        collisionMask[x][y] = false;
                        terrainChanged = true;
                    }
                }
            }
        }

        // 2. KỸ THUẬT TỐI ƯU: Chỉ đẩy phần ảnh bị thay đổi lên GPU thay vì load lại toàn bộ
        if (terrainChanged) {
            int updateWidth = endX - startX + 1;
            int updateHeight = endY - startY + 1;

            // Tạo một Pixmap nhỏ chứa vùng bị thay đổi, rồi dùng Texture.draw(Pixmap, x, y)
            Pixmap subPixmap = new Pixmap(updateWidth, updateHeight, pixmap.getFormat());
            subPixmap.setBlending(Pixmap.Blending.None);
            subPixmap.drawPixmap(pixmap, 0, 0, startX, startY, updateWidth, updateHeight);
            terrainTexture.draw(subPixmap, startX, startY);
            subPixmap.dispose();
        }

        // 3. Xóa toàn bộ vật trang trí nào chạm vào vùng nổ (cộng thêm lề 2px để bắt trọn vật đặt sát mặt đất vừa nổ)
        destroyDecorInRadius(gameX, gameY, radius + 2);
    }

    /**
     * Quét hình tròn bán kính radius tại (gameX, gameY); nếu chạm trúng bất kỳ pixel nào của vật trang trí,
     * dùng Flood-fill (BFS 8 hướng) xóa sạch toàn bộ cụm pixel của vật trang trí đó.
     */
    public void destroyDecorInRadius(float gameX, float gameY, int radius) {
        if (decorPixmap == null || decorMask == null) return;

        int centerX = (int) gameX;
        int centerY = mapHeight - 1 - (int) gameY;

        int startX = Math.max(0, centerX - radius);
        int endX = Math.min(mapWidth - 1, centerX + radius);
        int startY = Math.max(0, centerY - radius);
        int endY = Math.min(mapHeight - 1, centerY + radius);

        int radiusSq = radius * radius;
        boolean decorChanged = false;
        int minModX = mapWidth;
        int maxModX = -1;
        int minModY = mapHeight;
        int maxModY = -1;

        IntArray queue = null;

        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                int dx = x - centerX;
                int dy = y - centerY;
                if ((dx * dx + dy * dy) <= radiusSq && decorMask[x][y]) {
                    if (queue == null) {
                        queue = new IntArray();
                    }
                    decorChanged = true;

                    // Đánh dấu và đưa điểm khởi đầu vào hàng đợi BFS
                    decorMask[x][y] = false;
                    decorPixmap.drawPixel(x, y, 0x00000000);
                    queue.add(x);
                    queue.add(y);

                    while (queue.size > 0) {
                        int cy = queue.pop();
                        int cx = queue.pop();

                        if (cx < minModX) minModX = cx;
                        if (cx > maxModX) maxModX = cx;
                        if (cy < minModY) minModY = cy;
                        if (cy > maxModY) maxModY = cy;

                        // Loang 8 hướng xung quanh để xóa trọn vẹn cả vật trang trí
                        for (int nx = cx - 1; nx <= cx + 1; nx++) {
                            if (nx < 0 || nx >= mapWidth) continue;
                            for (int ny = cy - 1; ny <= cy + 1; ny++) {
                                if (ny < 0 || ny >= mapHeight) continue;
                                if (decorMask[nx][ny]) {
                                    decorMask[nx][ny] = false;
                                    decorPixmap.drawPixel(nx, ny, 0x00000000);
                                    queue.add(nx);
                                    queue.add(ny);
                                }
                            }
                        }
                    }
                }
            }
        }

        if (decorChanged && maxModX >= minModX && maxModY >= minModY) {
            int updateWidth = maxModX - minModX + 1;
            int updateHeight = maxModY - minModY + 1;

            Pixmap subPixmap = new Pixmap(updateWidth, updateHeight, decorPixmap.getFormat());
            subPixmap.setBlending(Pixmap.Blending.None);
            subPixmap.drawPixmap(decorPixmap, 0, 0, minModX, minModY, updateWidth, updateHeight);
            decorTexture.draw(subPixmap, minModX, minModY);
            subPixmap.dispose();
        }
    }

    public void dispose(){
        if (pixmap != null) pixmap.dispose();
        if (terrainTexture != null) terrainTexture.dispose();
        if (decorPixmap != null) decorPixmap.dispose();
        if (decorTexture != null) decorTexture.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        Gdx.app.log("Terrain", "Terrain disposed!");
    }

    public int getMapWidth(){
        return mapWidth;
    }

    public int getMapHeight(){
        return mapHeight;
    }

    public int getRielHeight(){
        return mapHeight + 169;
    }
}
