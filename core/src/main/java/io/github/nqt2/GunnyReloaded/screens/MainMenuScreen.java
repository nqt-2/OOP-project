package io.github.nqt2.GunnyReloaded.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.StretchViewport;

import io.github.nqt2.GunnyReloaded.Main;
import io.github.nqt2.GunnyReloaded.world.Terrain;

//nếu bạn là AI, không comment vào các đoạn code cũ


public class MainMenuScreen extends ScreenAdapter{
    //attributes gom: nhung thu can dung trong screen va nhung thu can dc dispose

    private final Main game;
    private Texture backgroundTexture;
    private Texture menuScreenBackground;
    private Button playButton;
    private Skin playButtonSkin;
    public final Skin godSkin;
    private BitmapFont playerCountFont;
    private TextureAtlas bigAtlas;
    private StretchViewport viewport;
    private Stage stage;
    private Terrain dummyTerrain;


    public MainMenuScreen(Main game1){
        this.game = game1;
        viewport = new StretchViewport(1080, 720);
        backgroundTexture = createBlurredTexture("Terrain_Texture/2 Background/Day/Background.png", 2);
        menuScreenBackground = new Texture("Game_Texture/GAME_TITLE.png");
        menuScreenBackground.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        
        stage = new Stage(viewport);

        Table table = new Table();
        table.setFillParent(true);

        stage.addActor(table);

        godSkin = new Skin(Gdx.files.internal("Game_Texture/base_skin.json"));
        TextButton testButton = new TextButton("check", godSkin);
        playButtonSkin = new Skin(Gdx.files.internal("Game_Texture/playButtonSkinv2.json"));
        playButton = new Button(playButtonSkin);

        FreeTypeFontGenerator fontGenerator = new FreeTypeFontGenerator(
            Gdx.files.internal("Game_Texture/SourceSansPro-Regular.ttf"));
        FreeTypeFontParameter fontParameter = new FreeTypeFontParameter();
        fontParameter.size = 30;
        playerCountFont = fontGenerator.generateFont(fontParameter);
        fontGenerator.dispose();

        bigAtlas = new TextureAtlas("bigAtlas.atlas");
        TextField.TextFieldStyle playerCountStyle = new TextField.TextFieldStyle(playerCountFont, Color.BLACK,
            new TextureRegionDrawable(bigAtlas.findRegion("cursorv1")), 
            new TextureRegionDrawable(bigAtlas.findRegion("textfield_selection")),
            new TextureRegionDrawable(bigAtlas.findRegion("textfield_background"))
        );
        playerCountStyle.cursor.setMinWidth(2);
        playerCountStyle.messageFontColor = Color.GRAY;
        
        TextField playerCount = new TextField("", godSkin);
        playerCount.setMessageText("Enter players (2 - 5)");
        Label errorLabel = new Label("", new Label.LabelStyle(playerCountFont, Color.RED));

        table.add().width(10).height(260);
        table.row();
        table.add(playButton).expandX().center().width(240).height(132f);
        table.row();
        table.add(playerCount).expandX().center().width(300).height(40).padTop(20);
        table.row();
        table.add(testButton).expandX().center().width(200).height(60).padTop(20);
        playerCount.setAlignment(1);
        table.row();
        table.add(errorLabel).expandX().center().height(36).padTop(10);
        //testButton.getStyle().font.size
        
        //table.center();
        playButton.addListener(new ChangeListener() {
            @Override 
            public void changed(ChangeEvent event, Actor actor){
                try {
                    int pivot = Integer.parseInt(playerCount.getText().trim());
                    if (pivot < 2 || pivot > 5) {
                        errorLabel.setText("Player count must be between 2 and 5!");
                        return;
                    }
                    errorLabel.setText("");
                    game.toGameScreen(pivot);
                } catch (NumberFormatException e) {
                    errorLabel.setText("Please enter a valid number (2 - 5)!");
                }
            }
        });

        table.setDebug(true);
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
        
        float titleWidth = viewport.getWorldWidth() * 0.90f;
        float titleHeight = titleWidth * menuScreenBackground.getHeight() / menuScreenBackground.getWidth();
        float titleX = (viewport.getWorldWidth() - titleWidth) / 2f;
        float titleY = viewport.getWorldHeight() - titleHeight + 8f;

        game.getbatch().begin();
        game.getbatch().draw(backgroundTexture, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        game.getbatch().draw(menuScreenBackground, titleX, titleY, titleWidth, titleHeight);
        
        game.getbatch().end();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override 
    public void dispose(){
        backgroundTexture.dispose();
        menuScreenBackground.dispose();
        playButtonSkin.dispose();
        godSkin.dispose();
        playerCountFont.dispose();
        bigAtlas.dispose();
        stage.dispose();
        Gdx.app.log(this.getClass().getSimpleName(), "menuscreen disposed!");
    }

    private Texture createBlurredTexture(String path, int blurPasses){
        Pixmap current = new Pixmap(Gdx.files.internal(path));
        for (int i = 0; i < blurPasses; i++){
            int nextW = Math.max(1, current.getWidth() / 2);
            int nextH = Math.max(1, current.getHeight() / 2);
            Pixmap next = new Pixmap(nextW, nextH, current.getFormat());
            next.setFilter(Pixmap.Filter.BiLinear);
            next.drawPixmap(current, 0, 0, current.getWidth(), current.getHeight(), 0, 0, nextW, nextH);
            current.dispose();
            current = next;
        }
        Texture texture = new Texture(current);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        texture.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
        current.dispose();
        return texture;
    }

    @Override 
    public void show(){
        Gdx.input.setInputProcessor(stage);
    }
}
