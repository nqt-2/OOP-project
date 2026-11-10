package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class UiComponent extends Actor{
    private float x;
    private float y;
    private float width;
    private float height;
    private TextureRegion uiTexture;

    public UiComponent(float x, float y, float width, float height, TextureRegion uiTexture, boolean visi){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.uiTexture = uiTexture;
        setVisible(visi);
    }

    public UiComponent(float x, float y, float width, float height, TextureRegion uiTexture){
        this(x, y, width, height, uiTexture, true);
    }

    public UiComponent(float x, float y, TextureRegion uiTexture) {
        this(x, y, uiTexture.getRegionWidth(), uiTexture.getRegionHeight(), uiTexture);        
    }

    public UiComponent(TextureRegion uiTexture){
        this(0,0,uiTexture);
    }

    public void setSize(float w, float h){
        width = w;
        height = h;
    }
    public void setWidth(float w){
        if(w >= 0f)width = w;
    }
    public void setHeight(float h){
        if(h >= 0f)height = h;
    }

    public void setY(int py){
        if(py >= 0f)y = py;
    }

    @Override 
    public void draw(Batch batch, float pAlpha){
        
        batch.draw(uiTexture, x, y, width, height);
    }

    public void alignCenter(int screenWidth, int screenHeight, int fromLeft, int fromBot){
        align(fromLeft, fromBot);
        width = screenWidth - 2*fromLeft;
        height = screenHeight - 2*fromBot;
    }

    public void align(int fromLeft, int fromBot){
        x = fromLeft;
        y = fromBot;
    }
}
