package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class UiComponent extends Actor implements Disposable{
    private float x;
    private float y;
    private float width;
    private float height;
    private Texture uiTexture;

    public UiComponent(float x, float y, float width, float height, Texture uiTexture) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.uiTexture = uiTexture;
    }

    public UiComponent(float x, float y, Texture uiTexture) {
        this(x, y, 0, 0, uiTexture);        
    }

    public void setSize(float w, float h){
        width = w;
        height = h;
    }

    public void setWidth(float w){
        width = w;
    }

    @Override 
    public void draw(Batch batch, float pAlpha){
        
        batch.draw(uiTexture, x, y, width, height);
    }

    @Override 
    public void dispose(){
        uiTexture.dispose();
    }
}
