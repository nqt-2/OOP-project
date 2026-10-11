package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;

import io.github.nqt2.GunnyReloaded.Main;
import io.github.nqt2.GunnyReloaded.world.GameWorld;

public class GameScreen extends ScreenAdapter {
    //attributes gom: nhung thu can dung trong screen va nhung thu can dc dispose

    private final Main game;
    private StretchViewport viewport;
    private GameWorld gameWorld;
    private Stage stagegame;
    private Skin returnButtonSkin;

    public GameScreen(Main tgame){
        game = tgame;
        viewport = new StretchViewport(1080, 720);
        gameWorld = new GameWorld("playerSkin.png");

        stagegame = new Stage(viewport);

        Table table = new Table();
        table.setFillParent(true);

        stagegame.addActor(table);

        returnButtonSkin = new Skin(Gdx.files.internal("returnButtonSkin.json"));
        Button returnButton = new Button(returnButtonSkin);
        table.add(returnButton).expand().top().right().width(50).height(50);

        returnButton.addListener(new ChangeListener() {
            @Override 
            public void changed(ChangeEvent event, Actor actor){
                game.toMenu();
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
        // 1. Xóa màn hình nền
        ScreenUtils.clear(Color.LIGHT_GRAY);

        // 2. Cập nhật toàn bộ logic game world (di chuyển, vật lý, đọc phím) ở đây:
        gameWorld.update(delta);

        // 3. Cập nhật và áp dụng ma trận camera từ Viewport của thế giới game
        viewport.apply();
        game.getbatch().setProjectionMatrix(viewport.getCamera().combined);
        
        // 4. Vẽ thế giới game (Sử dụng batch của game)
        game.getbatch().begin();
        gameWorld.render(game.getbatch());
        game.getbatch().end();

        // 5. Cập nhật logic và vẽ UI/Stage (NẰM NGOÀI khối begin/end ở trên)
        stagegame.act(Gdx.graphics.getDeltaTime());
        stagegame.draw();
    }

    @Override 
    public void dispose(){
        stagegame.dispose();
        returnButtonSkin.dispose();
        gameWorld.dispose();
        Gdx.app.log(this.getClass().getSimpleName(), "gamescreen disposed!");
    }

    @Override 
    public void show(){
        Gdx.input.setInputProcessor(stagegame);
    }
}
