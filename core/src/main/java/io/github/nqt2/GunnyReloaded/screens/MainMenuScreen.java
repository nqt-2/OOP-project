package io.github.nqt2.GunnyReloaded.screens;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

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
    private Pixmap dummyMap;
    private Texture background;
    private Texture mapPreviewTexture;
    private Texture backgroundPreviewTexture;
    private boolean terrainTransferred;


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
        TextButton mapButton = new TextButton("Choose map (PNG)", godSkin);
        TextButton backgroundButton = new TextButton("Choose background", godSkin);
        TextButton confirmButton = new TextButton("Use selected terrain", godSkin);
        playButtonSkin = new Skin(Gdx.files.internal("Game_Texture/playButtonSkinv2.json"));
        playButton = new Button(playButtonSkin);

        FreeTypeFontGenerator fontGenerator = new FreeTypeFontGenerator(
            Gdx.files.internal("Game_Texture/SourceSansPro-Regular.ttf"));
        FreeTypeFontParameter fontParameter = new FreeTypeFontParameter();
        fontParameter.size = 30;
        playerCountFont = fontGenerator.generateFont(fontParameter);
        fontGenerator.dispose();

        bigAtlas = new TextureAtlas("bigAtlas.atlas");
        
        
        TextField playerCount = new TextField("", godSkin);
        playerCount.setMessageText("Enter players (2 - 5)");
        Label errorLabel = new Label("", new Label.LabelStyle(playerCountFont, Color.RED));

        table.add(playButton).expandX().center().width(240).height(132f);
        table.row();
        table.add(playerCount).expandX().center().width(300).height(40).padTop(20);
        table.row();
        table.add(mapButton).expandX().left().width(460).height(60).padTop(20).padLeft(69);
        playerCount.setAlignment(1);
        table.row();
        table.add(backgroundButton).expandX().left().width(460).height(48).padTop(20).padLeft(69);
        table.row();
        table.add(confirmButton).expandX().left().width(460).height(48).padTop(20).padLeft(69);
        table.row();
        table.add(errorLabel).expandX().center().height(36).padTop(10).padBottom(20);
        //mapButton.getStyle().font.size
        
        table.bottom();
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

        mapButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                File selectedFile = chooseImageFile(true);
                if (selectedFile == null) return;

                Pixmap loadedMap = null;
                Texture loadedPreview = null;
                try {
                    loadedMap = new Pixmap(Gdx.files.absolute(selectedFile.getAbsolutePath()));
                    loadedPreview = new Texture(loadedMap);
                    loadedPreview.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                } catch (RuntimeException e) {
                    if (loadedMap != null) loadedMap.dispose();
                    if (loadedPreview != null) loadedPreview.dispose();
                    Gdx.app.error("MainMenuScreen", "Could not load map PNG.", e);
                    errorLabel.setText("Could not load map PNG.");
                    return;
                }

                if (dummyMap != null) dummyMap.dispose();
                if (mapPreviewTexture != null) mapPreviewTexture.dispose();
                dummyMap = loadedMap;
                mapPreviewTexture = loadedPreview;
                errorLabel.setText("");
            }
        });

        backgroundButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                File selectedFile = chooseImageFile(false);
                if (selectedFile == null) return;

                Texture loadedBackground = null;
                Texture loadedPreview = null;
                try {
                    com.badlogic.gdx.files.FileHandle file = Gdx.files.absolute(selectedFile.getAbsolutePath());
                    loadedBackground = new Texture(file);
                    loadedPreview = new Texture(file);
                    loadedPreview.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                } catch (RuntimeException e) {
                    if (loadedBackground != null) loadedBackground.dispose();
                    if (loadedPreview != null) loadedPreview.dispose();
                    Gdx.app.error("MainMenuScreen", "Could not load background image.", e);
                    errorLabel.setText("Could not load background image.");
                    return;
                }

                if (background != null) background.dispose();
                if (backgroundPreviewTexture != null) backgroundPreviewTexture.dispose();
                background = loadedBackground;
                backgroundPreviewTexture = loadedPreview;
                errorLabel.setText("");
            }
        });

        confirmButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (dummyMap == null || background == null) {
                    errorLabel.setText("Choose both a map PNG and a background image.");
                    return;
                }

                int pivot;
                try {
                    pivot = Integer.parseInt(playerCount.getText().trim());
                } catch (NumberFormatException e) {
                    errorLabel.setText("Please enter a valid number (2 - 5)!");
                    return;
                }
                if (pivot < 2 || pivot > 5) {
                    errorLabel.setText("Player count must be between 2 and 5!");
                    return;
                }

                dummyTerrain = new Terrain(dummyMap, null, background);
                dummyMap = null; mapPreviewTexture = null;
                background = null; backgroundPreviewTexture = null;
                game.toGameScreen(pivot, dummyTerrain);
                terrainTransferred = true;
                errorLabel.setText("");
            }
        });

        //table.setDebug(true);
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
        float titleY = viewport.getWorldHeight() - titleHeight - 15f;

        game.getbatch().begin();
        game.getbatch().draw(backgroundTexture, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        float previewX = viewport.getWorldWidth() * 0.67f;
        float previewY = viewport.getWorldHeight() * 0.15f;
        float previewWidth = viewport.getWorldWidth() * 0.29f;
        float previewHeight = viewport.getWorldHeight() * 0.34f;
        if (backgroundPreviewTexture != null) {
            drawPreview(backgroundPreviewTexture, previewX, previewY, previewWidth, previewHeight);
        }
        if (mapPreviewTexture != null) {
            drawPreview(mapPreviewTexture, previewX, previewY, previewWidth, previewHeight);
        }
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
        if (dummyMap != null) dummyMap.dispose();
        if (background != null) background.dispose();
        if (mapPreviewTexture != null) mapPreviewTexture.dispose();
        if (backgroundPreviewTexture != null) backgroundPreviewTexture.dispose();
        if (dummyTerrain != null && !terrainTransferred) dummyTerrain.dispose();
        Gdx.app.log(this.getClass().getSimpleName(), "menuscreen disposed!");
    }

    private File chooseImageFile(boolean pngOnly) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(pngOnly ? "Choose map PNG" : "Choose background image");
        chooser.setAcceptAllFileFilterUsed(false);
        if (pngOnly) {
            chooser.setFileFilter(new FileNameExtensionFilter("PNG images (*.png)", "png"));
        } else {
            chooser.setFileFilter(new FileNameExtensionFilter(
                "Images (*.png, *.jpg, *.jpeg, *.bmp, *.tga)", "png", "jpg", "jpeg", "bmp", "tga"));
        }
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    private void drawPreview(Texture texture, float x, float y, float width, float height) {
        float scale = Math.min(width / texture.getWidth(), height / texture.getHeight());
        float drawWidth = texture.getWidth() * scale;
        float drawHeight = texture.getHeight() * scale;
        game.getbatch().draw(texture, x + (width - drawWidth) / 2f, y + (height - drawHeight) / 2f,
            drawWidth, drawHeight);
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
