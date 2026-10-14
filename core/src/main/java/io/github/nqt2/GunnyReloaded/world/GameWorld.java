package io.github.nqt2.GunnyReloaded.world;


import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;

import io.github.nqt2.GunnyReloaded.entities.Player;
import io.github.nqt2.GunnyReloaded.entities.base.Character;

import io.github.nqt2.GunnyReloaded.managers.CollisionManager;
import io.github.nqt2.GunnyReloaded.managers.ProjectilePlayerHandler;

import java.util.ArrayList;
import java.util.List;

public class GameWorld {
    private Terrain terrain;
    private Player player;
    private Texture playerSkin;
    private List<Character> characters;

    private Texture bulletTexture;
    private TextureRegion bulletTextureRegion;

    private CollisionManager collisionManager;
    private ProjectilePlayerHandler projectilePlayerHandler;

    private float gravity = -980f;

    public GameWorld(String playerSkinPath){
        terrain = new Terrain("test_terrain.png", "craftpix-net-846754-free-green-zone-tileset-pixel-art\\2 Background\\Day\\Background.png");
        player = new Player(0, 0);
        playerSkin = new Texture(playerSkinPath);
        bulletTexture = new Texture("Projectile_Texture\\tmp-projectile-2.png");
        bulletTextureRegion = new TextureRegion(bulletTexture);

        characters = new ArrayList<>();
        characters.add(player);

        collisionManager = new CollisionManager();
        projectilePlayerHandler = new ProjectilePlayerHandler(collisionManager);
    }

    public void update(float dt) {
        // 1. Cập nhật input và vật lý Player
        player.handleInput(dt);
        player.update(dt, gravity);

        // 2: Lắng nghe phím bắn (ví dụ bấm SPACE để test bắn)
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            // Tạm truyền lực 800f, gió 0f, texture đạn tạm thời là null (hoặc lấy từ AssetManager)
            projectilePlayerHandler.fire(player, 800f, 0f, bulletTextureRegion);
        }

        // 2. Cập nhật toàn bộ đạn và check va chạm thông qua Handler
        projectilePlayerHandler.update(dt, terrain, characters);
    }

    public void render(SpriteBatch batch) {
        terrain.render(batch);
        player.render(batch, playerSkin); // Truyền texture thực tế
        projectilePlayerHandler.render(batch);
    }

    public void render(SpriteBatch batch, float screenWidth, float screenHeight){
        terrain.render(batch, (int)screenWidth, (int)screenHeight);
        player.render(batch, playerSkin); 
        projectilePlayerHandler.render(batch);

    }

    public void dispose(){
        terrain.dispose();
        playerSkin.dispose();
        bulletTexture.dispose();
    
    }

    public ProjectilePlayerHandler getProjectilePlayerHandler() {
        return projectilePlayerHandler;
    }
}
