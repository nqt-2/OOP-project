package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Weapon {
    private static final float SPREAD_ANGLE_STEP = 5f;

    private String name;
    private TextureRegion bulletTexture;
    private int projectileNumber;
    private float projectileWindEffectiveness;
    private int projectileDamage;
    private int projectileExplosionRadius;
    private float maxFirePower;
    protected boolean bulletAerodynamic;
    public TextureRegion weaponTexture;
    private float width, height;

    public Weapon(int count, float windeff, int dmg, int xplrad, float maxpower, TextureRegion texture) {
        this("Weapon", count, windeff, dmg, xplrad, maxpower, texture);
    }

    public Weapon(String name, int count, float windeff, int dmg, int xplrad, float maxpower, TextureRegion texture, boolean aer, TextureRegion wtexture, float width, float height) {
        this.name = name;
        this.projectileNumber = Math.max(1, count);
        this.projectileWindEffectiveness = windeff;
        this.projectileDamage = dmg;
        this.projectileExplosionRadius = xplrad;
        this.maxFirePower = maxpower;
        this.bulletTexture = texture;
        bulletAerodynamic = aer;
        weaponTexture = wtexture;
        this.width = width;
        this.height = height;
    }

    public Weapon(String name, int count, float windeff, int dmg, int xplrad, float maxpower, TextureRegion texture){
        this(name, count, windeff, dmg, xplrad, maxpower, texture, false, texture, 19*1.5f, 23*1.5f);
    }

    public List<Projectile> fire(Vector2 spawnPos, float baseAngleDeg, float chargeRatio, float windForce) {
        List<Projectile> spawnedProjectiles = new ArrayList<>();
        float actualPower = chargeRatio * maxFirePower;
        float startAngleOffset = -((projectileNumber - 1) / 2f) * SPREAD_ANGLE_STEP;

        for (int i = 0; i < projectileNumber; i++) {
            float angle = baseAngleDeg + startAngleOffset + (i * SPREAD_ANGLE_STEP);
            Projectile p = new Projectile(
                spawnPos.x,
                spawnPos.y,
                angle,
                actualPower,
                windForce,
                projectileWindEffectiveness,
                projectileExplosionRadius,
                projectileDamage,
                bulletTexture,
                bulletAerodynamic
            );
            spawnedProjectiles.add(p);
        }
        return spawnedProjectiles;
    }

    public String getName() {
        return name;
    }

    public void draw(SpriteBatch batch, float x, float y, float angle){
        float flip = angle>90 ? -1 : 1;

        batch.draw(
            weaponTexture,
            x, y,
            0, height/2f,
            width, height,
            1, flip,
            angle //dvi. : do.
        );
    }
}
