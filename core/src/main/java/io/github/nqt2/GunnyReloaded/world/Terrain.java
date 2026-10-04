package io.github.nqt2.GunnyReloaded.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Terrain {
    private Pixmap pixmap;
    private Texture terrainTexture;
    private int width;
    private int height;
    public Terrain(int width, int height){
        this.width = width;
        this.height = height;
        pixmap = new Pixmap(width,height,Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(new Color(0,0,0,0f));
        pixmap.fill();

        pixmap.setColor(Color.GREEN);

        int groundLevel = height - 100;
        pixmap.fillRectangle(0,groundLevel,width,100);

        terrainTexture = new Texture(pixmap);
    }
    public void render(SpriteBatch batch){
        batch.draw(terrainTexture,0,0);
    }

    public void dispose(){
        pixmap.dispose();
        terrainTexture.dispose();
    }
}

