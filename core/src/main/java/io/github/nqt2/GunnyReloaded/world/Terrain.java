package io.github.nqt2.GunnyReloaded.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;

public class Terrain {
    private Pixmap pixmap;
    private Texture terrainTexture;
    private int mapWidth;
    private int mapHeight;
    private boolean[][] collisionMask = new boolean[mapWidth][mapHeight];

    public Terrain(String mapAssetPath){
        this.pixmap = new Pixmap(Gdx.files.internal(mapAssetPath));
        this.terrainTexture = new Texture(pixmap);
        this.mapWidth = pixmap.getWidth();
        this.mapHeight = pixmap.getHeight();
    }

    public Terrain(int width, int height){
        this.pixmap = new Pixmap(Gdx.files.internal("test_terrain.png"));
        this.terrainTexture = new Texture(pixmap);
        this.mapWidth = width;
        this.mapHeight = height;
    }
    
    public boolean isSolid(float x, float y){
        int px = (int)x;
        int py = - (int) y;
        if(px < 0 || px >= mapWidth || py <0 || py >= mapHeight) return false;
        int pixelColor = pixmap.getPixel(px, py);
        int alpha = pixelColor & 0x000000ff;
        return alpha > 0;
    }
    public void render(SpriteBatch batch){
        batch.draw(terrainTexture,0,0,mapWidth,mapHeight);
    }

    public void generateCollisionMask(){
        for(int i = 0; i < mapWidth; i++){
            for(int j = 0; j < mapHeight; j++){
                int py = mapHeight - 1 - 
                j;
                int pixelColor = pixmap.getPixel(i, py);
                int alpha = pixelColor & 0x000000ff;
                collisionMask[i][j] = (alpha > 0);
            }
        }
    }
    public void dispose(){
        pixmap.dispose();
        terrainTexture.dispose();
        System.out.println("Terrain disposed!");
    }
}