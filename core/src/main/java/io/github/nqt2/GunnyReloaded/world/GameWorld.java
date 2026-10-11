package io.github.nqt2.GunnyReloaded.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;

import io.github.nqt2.GunnyReloaded.entities.Player;

public class GameWorld {
    private Terrain terrain;
    private Player player;
    private Texture playerSkin;

    public GameWorld(String playerSkinPath){
        terrain = new Terrain("test_terrain.png", "tmp-map.png");
        player = new Player(0, 0);
        playerSkin = new Texture(playerSkinPath);
    }

    public void render(SpriteBatch batch){
        
        terrain.render(batch);
        player.render(batch, playerSkin);

    }

    public void dispose(){
        terrain.dispose();
        playerSkin.dispose();
        System.err.println("GameWorld disposed!");
    }
}
