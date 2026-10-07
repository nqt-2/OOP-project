package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.nqt2.GunnyReloaded.Main;

public class MainMenuScreen extends ScreenAdapter{
    private final Main game;
    private Texture menuScreenBackground;
    private FitViewport viewport;
    private Skin playButtonSkin;

    public MainMenuScreen(Main game){
        this.game = game;
        viewport = new FitViewport(16, 12);
        menuScreenBackground = new Texture("demomenu_removebg.png");
        playButtonSkin = new Skin(Gdx.files.internal("playButtonSkin.json"));
        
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
        game.getbatch().draw(menuScreenBackground, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        game.getbatch().end();
    }

    @Override 
    public void dispose(){
        menuScreenBackground.dispose();
        System.out.println("screen dispose succeeded");
    }
}
