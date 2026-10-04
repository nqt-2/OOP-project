package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.nqt2.GunnyReloaded.Main;

public class MainMenuScreen extends ScreenAdapter{
    private final Main game;
    private Texture menuScreenBackground;
    private FitViewport viewport;

    public MainMenuScreen(Main game){
        this.game = game;
        viewport = new FitViewport(16, 12);
        menuScreenBackground = new Texture("demomenu_removebg.png");
    }

    @Override 
    public void resize(int width, int height){
        viewport.update(width, height, true);
    }

    @Override 
    public void render(float delta){
        ScreenUtils.clear(Color.LIGHT_GRAY);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        
        game.batch.begin();
        game.batch.draw(menuScreenBackground, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        game.batch.end();
    }

    @Override 
    public void dispose(){
        menuScreenBackground.dispose();
        System.out.println("screen dispose succeeded");
    }
}
