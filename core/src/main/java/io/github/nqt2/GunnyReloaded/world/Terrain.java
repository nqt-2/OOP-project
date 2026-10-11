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

    public Terrain(String mapAssetPath){
        this.pixmap = new Pixmap(Gdx.files.internal(mapAssetPath));
        this.terrainTexture = new Texture(pixmap);
        this.mapWidth = Gdx.graphics.getWidth();
        this.mapHeight = Gdx.graphics.getHeight();
    }

    public Terrain(int width, int height){
        this.pixmap = new Pixmap(Gdx.files.internal("test_map-removebg.png"));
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

    public void dispose(){
        pixmap.dispose();
        terrainTexture.dispose();
        Gdx.app.log(this.getClass().getSimpleName(), "Terrain disposed!");
    }
}