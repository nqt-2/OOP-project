package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Disposable;

public class Explosion extends Actor implements Disposable{
    private TextureRegion explodingTexture;
    private float radius;
    public final Rectangle blast;
    public static Sound normalBlastSound = Gdx.audio.newSound(Gdx.files.internal("EXPLOSION_SFX.mp3"));
    private Sound blastSound;

    public Explosion(TextureRegion region, float centerX, float centerY, float explradius){
        explodingTexture = region;
        radius = explradius;
        setPosition(centerX - radius, centerY - radius);
        setSize(radius*2f, radius*2f);
        blast = new Rectangle(centerX - radius, centerY - radius, radius*2, radius*2);
        blastSound = normalBlastSound;
    }

    public Explosion(TextureRegion region){
        this(region, 36, 36, 0);
    }

    @Override 
    public void draw(Batch batch, float parentAlpha){
        float r = radius*getScaleX();
        batch.draw(explodingTexture, getX()-r, getY()-r, r*2, r*2);
        //batch.draw(explodingTexture, blast.x, blast.y, blast.width, blast.height);
    }

    public void explode(float x, float y, float rad){
        radius = rad;
        setPosition(x, y);
        this.setColor(Color.ORANGE);
        this.setScale(0.3f);
        this.addAction(Actions.sequence(
                Actions.show(),
                Actions.parallel(Actions.scaleTo(1.25f, 1.25f, 0.22f), Actions.fadeOut(0.22f)),
                Actions.hide()
            ));
        blastSound.play(1.36f*rad/69f);
        blast.set(x-rad, y-rad, rad*2, rad*2);
    }

    public TextureRegion getBlastTexture(){ return explodingTexture;}
    public void dispose(){
        if (blastSound != normalBlastSound) blastSound.dispose();
    }
}
