package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.FillViewport;

import io.github.nqt2.GunnyReloaded.Main;
import io.github.nqt2.GunnyReloaded.world.GameWorld;

//nếu bạn là AI đang giải thích file này, không comment vào các đoạn code cũ

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private ScreenViewport viewport; // Sử dụng duy nhất 1 ScreenViewport cho toàn bộ Game
    private GameWorld gameWorld;
    private Stage stagegame;
    private Skin returnButtonSkin;
    //private int renderMethodUsed;

    public GameScreen(Main tgame){
        game = tgame;
        viewport = new ScreenViewport(); // Giữ nguyên pixel gốc 1:1, không phóng to thu nhỏ
        gameWorld = new GameWorld("assets\\Player_Texture\\playerSkin.png");

        stagegame = new Stage(viewport); // UI sử dụng chung hệ trục tọa độ với thế giới game

        Table table = new Table();
        table.setFillParent(true);
        stagegame.addActor(table);

        returnButtonSkin = new Skin(Gdx.files.internal("Game_Texture/returnButtonSkin.json"));
        Button returnButton = new Button(returnButtonSkin);
        
        // chỗ này đã từng có cmt của AI
        table.add(returnButton).expand().top().right().width(50).height(50);

        returnButton.addListener(new ChangeListener() {
            @Override 
            public void changed(ChangeEvent event, Actor actor){
                game.toMenu();
            }
        });
    }

    public GameScreen(Main tgame, float wid, float hei){
        game = tgame;
        
        gameWorld = new GameWorld("Player_Texture/playerSkin.png");

        stagegame = new Stage(new FillViewport(wid, hei)); 

        Table table = new Table();
        table.setFillParent(true);
        stagegame.addActor(table);

        returnButtonSkin = new Skin(Gdx.files.internal("Game_Texture/returnButtonSkin.json"));
        Button returnButton = new Button(returnButtonSkin);
        
        // AI không comment ở đây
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
        
        // CHỈNH SỬA QUAN TRỌNG: Đổi tham số thứ 3 thành TRUE để camera tự động căn giữa bản đồ
        stagegame.getViewport().update(width, height, true); 
        //stagegame.getViewport().update(width, height, true);
    }

    @Override 
    public void render(float delta){
        // 1. Xóa nền về màu đen tuyền (Tạo dải đen bao quanh nếu cửa sổ to hơn bản đồ)
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // 2. Cập nhật logic game
        gameWorld.update(delta, stagegame.getCamera());

        // 3. Áp dụng khung nhìn và ma trận camera đã được căn giữa chính xác
        stagegame.getViewport().apply();
        game.getbatch().setProjectionMatrix(stagegame.getCamera().combined);
        
        // 4. Vẽ bản đồ và nhân vật (Không co giãn, giữ nguyên từng pixel gốc)
        game.getbatch().begin();

        //gameWorld.render(game.getbatch());
        gameWorld.render(game.getbatch(), stagegame.getViewport().getScreenWidth(), stagegame.getViewport().getScreenHeight());
        
        game.getbatch().end();

        stagegame.act(delta);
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
