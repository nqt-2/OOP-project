package io.github.nqt2.GunnyReloaded;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.nqt2.GunnyReloaded.world.*;
import io.github.nqt2.GunnyReloaded.screens.MainMenuScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public SpriteBatch batch;
    private Terrain terrain;
    private SpriteBatch terrainBatch;

    public void map_rendering(){
        terrainBatch.begin();
        terrain.render(terrainBatch);
        terrainBatch.end();
    }
    
    @Override
    public void create() {
        batch = new SpriteBatch();
        terrainBatch = new SpriteBatch();
        terrain = new Terrain("assets\\test_map-removebg.png");
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        //super.render();
        map_rendering();
    }

    @Override
    public void dispose() {
        batch.dispose();
        super.dispose();
    }
}
