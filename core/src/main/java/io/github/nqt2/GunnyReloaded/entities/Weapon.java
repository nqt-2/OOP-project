package io.github.nqt2.GunnyReloaded.entities;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Weapon {
    private static final float SPREAD_ANGLE_STEP = 5f;

    private String name;
    private TextureRegion weaponTexture;
    private int projectileNumber;
    private float projectileWindEffectiveness;
    private int projectileDamage;
    private int projectileExplosionRadius;
    private float maxFirePower;

    public Weapon(int count, float windeff, int dmg, int xplrad, float maxpower, TextureRegion texture) {
        this("Weapon", count, windeff, dmg, xplrad, maxpower, texture);
    }

    public Weapon(String name, int count, float windeff, int dmg, int xplrad, float maxpower, TextureRegion texture) {
        this.name = name;
        this.projectileNumber = Math.max(1, count);
        this.projectileWindEffectiveness = windeff;
        this.projectileDamage = dmg;
        this.projectileExplosionRadius = xplrad;
        this.maxFirePower = maxpower;
        this.weaponTexture = texture;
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
                projectileExplosionRadius, // explosrad đứng trước
                projectileDamage,          // dmg đứng sau
                weaponTexture
            );
            spawnedProjectiles.add(p);
        }
        return spawnedProjectiles;
    }

    public String getName() {
        return name;
    }
}