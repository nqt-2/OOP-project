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
        System.out.println("Width: " + mapWidth + " Height: " + mapHeight);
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
        batch.draw(terrainTexture,0,0);
    }

    public void dispose(){
        pixmap.dispose();
        terrainTexture.dispose();
    }
}

