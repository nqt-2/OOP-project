package io.github.nqt2.GunnyReloaded;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.nqt2.GunnyReloaded.entities.Explosion;
import io.github.nqt2.GunnyReloaded.screens.GameScreen;
import io.github.nqt2.GunnyReloaded.screens.MainMenuScreen;
import io.github.nqt2.GunnyReloaded.world.Terrain;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    private SpriteBatch batch;
    private MainMenuScreen menuScreen;
    private GameScreen gameScreen;

    @Override
    public void create() {
        batch = new SpriteBatch();
        menuScreen = new MainMenuScreen(this);
        this.setScreen(menuScreen);
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
        if (gameScreen != null) gameScreen.dispose();
        if (menuScreen != null) menuScreen.dispose();
        if (Explosion.normalBlastSound != null) Explosion.normalBlastSound.dispose();
    }

    public SpriteBatch getbatch(){
        return batch;
    }

    public boolean toGameScreen(int playerCount, Terrain t){
        boolean creatednew = false;
        if (gameScreen == null){
            gameScreen = new GameScreen(this, playerCount, t);
            creatednew = true;
        }
        setScreen(gameScreen);
        return creatednew;
    }

    public boolean toGameScreen(int pc){
        return toGameScreen(pc, null);
    }

    public boolean toGameScreen(){
        return toGameScreen(4);
    }

    public void toMenu(boolean newGameScreen){
        setScreen(menuScreen);
        if (newGameScreen){
            gameScreen.dispose();
            gameScreen = null;
        }
    }

    public MainMenuScreen getMenuScreen(){return menuScreen;}
}
