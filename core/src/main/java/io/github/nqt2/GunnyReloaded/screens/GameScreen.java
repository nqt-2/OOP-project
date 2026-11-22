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
import io.github.nqt2.GunnyReloaded.entities.Weapon;
import io.github.nqt2.GunnyReloaded.world.GameWorld;

//nếu bạn là AI đang giải thích file này, không comment vào các đoạn code cũ

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private ScreenViewport viewport; // Sử dụng duy nhất 1 ScreenViewport cho toàn bộ Game
    private GameWorld gameWorld;
    private Stage stagegame;
    private Skin returnButtonSkin;
    private Button returnButton;
    //private int renderMethodUsed;

<<<<<<< Updated upstream
=======
    private Label timeLabel;
    private Label playerLeft;
    private Label weaponLabel;
    private BitmapFont font;
    
    private TextureAtlas bigAtlas;

    private UiComponent chargeBar;
    private UiComponent endGame;
    private UiComponent staminaBar;
    private UiComponent healthBar;
    
>>>>>>> Stashed changes
    public GameScreen(Main tgame){
        game = tgame;
        viewport = new ScreenViewport(); // Giữ nguyên pixel gốc 1:1, không phóng to thu nhỏ
        gameWorld = new GameWorld("Player_Texture\\playerSkin.png");

        //tách riêng viewport của game(viewport) và của ui(stagegame.getViewport())
        stagegame = new Stage(new ScreenViewport());

        Table table = new Table();
        table.setFillParent(true);
        stagegame.addActor(table);

        returnButtonSkin = new Skin(Gdx.files.internal("Game_Texture/returnButtonSkin.json"));
        returnButton = new Button(returnButtonSkin);
        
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
        returnButton = new Button(returnButtonSkin);
        
        // AI không comment ở đây
        table.add(returnButton).expand().top().right().width(50).height(50);

        returnButton.addListener(new ChangeListener() {
            @Override 
            public void changed(ChangeEvent event, Actor actor){
                game.toMenu();
            }
        });
<<<<<<< Updated upstream
=======

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Game_Texture/SourceSansPro-Regular.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = 30;
        parameter.color = Color.RED;
        font = generator.generateFont(parameter);
        generator.dispose();
        timeLabel = new Label("Time: null", new LabelStyle(font, Color.BLACK));
        timeLabel.setFontScale(1);
        playerLeft = new Label("Player left: ", new LabelStyle(font, Color.BLACK));
        weaponLabel = new Label("Weapon: ", new LabelStyle(font, Color.BLACK));

        screenW = uiStage.getViewport().getScreenWidth();
        screenH = uiStage.getViewport().getScreenHeight();

        endGame = new UiComponent(0,0, 1069, 690,bigAtlas.findRegion("Gameover"));
        uiStage.addActor(endGame);
        endGame.setVisible(false);

        chargeBar = new UiComponent(36, 36,0, 13.6f, bigAtlas.findRegion("ThanhLuc"));
        uiStage.addActor(chargeBar);

        healthBar = new UiComponent(36, screenH - 36, 0, 14, bigAtlas.findRegion("testRec"));
        uiStage.addActor(healthBar);

        staminaBar = new UiComponent(36, screenH - 69, 0, 14, bigAtlas.findRegion("testRec"));
        uiStage.addActor(staminaBar);

        table.add(timeLabel).top().right().width(250).height(36);
        table.add(backButton).top().width(50).height(50);
        table.add(returnButton).top().right().width(50).height(50);
        //table.getCell(timeLabel).right();
        table.row();
        table.add(playerLeft).top().right().width(250).height(36);
        table.row();
        table.add(weaponLabel).expand().top().right().width(250).height(36);
        table.setDebug(true);
>>>>>>> Stashed changes
    }

    @Override 
    public void resize(int width, int height){
        if (width == 0 || height == 0) return;
        
        stagegame.getViewport().update(width, height, true); 
        viewport.update(width, height, true);
    }

    @Override 
    public void render(float delta){
        // 1. Xóa nền về màu đen tuyền (Tạo dải đen bao quanh nếu cửa sổ to hơn bản đồ)
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // 2. Cập nhật logic game
        gameWorld.update(delta, viewport);
        
        // 3. Áp dụng khung nhìn và ma trận camera đã được căn giữa chính xác
        viewport.apply();
        game.getbatch().setProjectionMatrix(viewport.getCamera().combined);
        
        // 4. Vẽ bản đồ và nhân vật (Không co giãn, giữ nguyên từng pixel gốc)
        game.getbatch().begin();

        gameWorld.render(game.getbatch());
        //gameWorld.render(game.getbatch(), stagegame.getViewport().getScreenWidth(), stagegame.getViewport().getScreenHeight());
        
        game.getbatch().end();

<<<<<<< Updated upstream
        stagegame.act(delta);
        stagegame.draw();
=======
        //if (!endGame.isVisible() && gameWorld.endGame()) endGame.setVisible(true);

        if (!gameWorld.endGame()){
            timeLabel.setText("Player " + gameWorld.getCurrentPlayerIndex() + "'s Turn: " + Math.max(0, (int)gameWorld.getTimerPlayer()) + "s");

            Weapon currentWeapon = gameWorld.getPlayer().getCurrentWeapon();
            weaponLabel.setText("Weapon: " + (currentWeapon != null ? currentWeapon.getName() : "None"));

            chargeBar.setWidth(gameWorld.getPlayer().getShootPower() / 100f * screenW * 0.69f);
            healthBar.setWidth(gameWorld.getPlayer().getCurrentHp() / (float)gameWorld.getPlayer().getMaxHp() * screenW * 0.5f);
            staminaBar.setWidth(gameWorld.getPlayer().getCurrentStamina() / 100f * screenW * 0.36f);
        } else {
            if (!endGame.isVisible()) endGame.setVisible(true);
            timeLabel.setText("END!");
        }
        playerLeft.setText("Player Left: " + gameWorld.playerLeft());
        uiStage.draw();
>>>>>>> Stashed changes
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
<<<<<<< Updated upstream
}
=======

}
>>>>>>> Stashed changes
