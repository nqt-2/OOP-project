package io.github.nqt2.GunnyReloaded.entities;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;

public class Clustering extends Projectile{
    private int childCount = 3;
    private float dmgAmp = 0.25f, explodeAmp = 0.25f, powerAmp = 0.1f;

    public Clustering(float startX, float startY, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion, boolean aer, float knockbackAmplifier, TextureRegion blastTexture, int cc, float da, float ea, float pa){
        super(startX, startY, angleDeg, power, windForce, windEffectiveness, explosrad, dmg, textureRegion, aer, knockbackAmplifier, blastTexture);
        childCount = cc;
        dmgAmp = da;
        explodeAmp = ea;
        powerAmp = pa;
    }

    public Clustering(float startX, float startY, float angleDeg, float power, float windForce, float windEffectiveness, int explosrad, int dmg, TextureRegion textureRegion, boolean aer, float knockbackAmplifier, TextureRegion blastTexture){
        this(startX, startY, angleDeg, power, windForce, windEffectiveness, explosrad, dmg, textureRegion, aer, knockbackAmplifier, blastTexture, 3, 0.25f, 0.25f, 0.4f);
    }

    @Override
    public void destroyProjectile(Stage stage, List<Projectile> active){
        super.destroyProjectile(stage, active);
        for(int i=0; i<childCount; i++){
            active.add(
            new Projectile(position.x, position.y,
            MathUtils.random(30, 150),
            velocity.len()*powerAmp,
            windForce, windEffectiveness,
            (int)(explosionRadius*explodeAmp), (int)(damage*dmgAmp),
            textureRegion, aerodynamic,
            knockback, projBlast.getBlastTexture()
        ));
        }
    }
}
