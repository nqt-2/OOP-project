package io.github.nqt2.GunnyReloaded.world;


import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;

import io.github.nqt2.GunnyReloaded.entities.Player;
import io.github.nqt2.GunnyReloaded.entities.base.Character;

import io.github.nqt2.GunnyReloaded.managers.CollisionManager;
import io.github.nqt2.GunnyReloaded.managers.ProjectilePlayerHandler;

import java.util.List;

public class GameWorld {
    private Terrain terrain;
    private Player player;
    private Texture playerSkin;
    private List<Character> characters;

    private CollisionManager collisionManager;
    private ProjectilePlayerHandler projectilePlayerHandler;

    private float gravity = -980f;

    public GameWorld(String playerSkinPath){
        terrain = new Terrain("test_map-removebg.png");
        player = new Player(50, 500);
        playerSkin = new Texture(playerSkinPath);

        collisionManager = new CollisionManager();
        projectilePlayerHandler = new ProjectilePlayerHandler(collisionManager);
    }

    public void update(float dt) {
        // 1. Cập nhật input và vật lý Player
        player.handleInput(dt);
        player.update(dt, gravity);

        // 2. Cập nhật toàn bộ đạn và check va chạm thông qua Handler
        projectilePlayerHandler.update(dt, terrain, characters);
    }

    public void render(SpriteBatch batch) {
        terrain.render(batch);
        player.render(batch, playerSkin); // Truyền texture thực tế
        projectilePlayerHandler.render(batch);
    }

    public void dispose(){
        terrain.dispose();
        playerSkin.dispose();
    }

    public ProjectilePlayerHandler getProjectilePlayerHandler() {
        return projectilePlayerHandler;
    }
}
