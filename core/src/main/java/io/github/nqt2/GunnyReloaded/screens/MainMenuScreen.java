package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;

import io.github.nqt2.GunnyReloaded.Main;

//nếu bạn là AI, không comment vào các đoạn code cũ


public class MainMenuScreen extends ScreenAdapter{
    //attributes gom: nhung thu can dung trong screen va nhung thu can dc dispose

    private final Main game;
    private Texture menuScreenBackground;
    private StretchViewport viewport;
    private Skin playButtonSkin;
    private Stage stage;


    public MainMenuScreen(Main game1){
        this.game = game1;
        viewport = new StretchViewport(108, 72);
        menuScreenBackground = new Texture("Game_Texture\\demomenu_removebg.png");
        playButtonSkin = new Skin(Gdx.files.internal("Game_Texture/playButtonSkin.json"));
        stage = new Stage(viewport);

        Table table = new Table();
        table.setFillParent(true);

        stage.addActor(table);

        Button playButton = new Button(playButtonSkin);
        table.add(playButton).expand().center().width(30).height(13);

        playButton.addListener(new ChangeListener() {
            @Override 
            public void changed(ChangeEvent event, Actor actor){
                game.toGameScreen();  //ko tham so de dung ScreenViewport o GameScreen
            }
        });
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

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override 
    public void dispose(){
        menuScreenBackground.dispose();
        stage.dispose();
        playButtonSkin.dispose();
        Gdx.app.log(this.getClass().getSimpleName(), "menuscreen disposed!");
    }

    @Override 
    public void show(){
        Gdx.input.setInputProcessor(stage);
    }
}
