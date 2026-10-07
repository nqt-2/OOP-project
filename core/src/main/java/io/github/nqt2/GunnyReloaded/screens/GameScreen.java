package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.nqt2.GunnyReloaded.Main;
import io.github.nqt2.GunnyReloaded.world.GameWorld;

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private FitViewport viewport;
    GameWorld gameWorld;

    public GameScreen(Main tgame){
        game = tgame;
        viewport = new FitViewport(1080, 720);
        gameWorld = new GameWorld("playerSkin.png");
    }

    @Override 
    public void resize(int width, int height){
        if (width == 0 || height == 0) return;
        viewport.update(width, height, true);
    }

     @Override 
    public void render(float delta){
        ScreenUtils.clear(Color.LIGHT_GRAY);
        viewport.apply();
        game.getbatch().setProjectionMatrix(viewport.getCamera().combined);
        
        game.getbatch().begin();
        gameWorld.render(game.getbatch());
        game.getbatch().end();
    }

    @Override 
    public void dispose(){
        gameWorld.dispose();
    }
}
