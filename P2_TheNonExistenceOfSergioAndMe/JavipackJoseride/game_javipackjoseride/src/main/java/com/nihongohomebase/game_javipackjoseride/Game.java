package com.nihongohomebase.game_javipackjoseride;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.Sceneride;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameConstants;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameData;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameScenePause;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRunInfinite;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneEndMenu;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRunScripted;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneTitle;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneChallengeMenu;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Orquesta el ciclo de vida del juego y sus escenas.
 *
 * <p>La instancia crea una sola vez las escenas y los datos compartidos; las
 * transiciones solo cambian la escena activa. La carga de recursos reserva
 * identificadores en los backends y el desmontaje debe liberar esos recursos.</p>
 */
public class Game implements Sceneride {
    final GameConstants constants = new GameConstants();
    final GameData gameData = new GameData();
    GameSceneType sceneCurrent;
    final GameSceneTitle sceneTitle = new GameSceneTitle(constants);
    final GameSceneChallengeMenu sceneChallenge = new GameSceneChallengeMenu(constants, gameData);
    final GameSceneRunInfinite sceneInfinite = new GameSceneRunInfinite(constants, gameData);
    final GameSceneRunScripted sceneScripted = new GameSceneRunScripted(constants, gameData);
    final GameSceneEndMenu sceneEnd = new GameSceneEndMenu(constants);
    final GameScenePause scenePause = new GameScenePause(constants, gameData);
    // ...
    boolean isGamePaused() {
        return gameData.isGamePaused;
    }

    public Game(GameSceneType initialScene) {
        this.sceneCurrent = initialScene;
    }
    public void init(TimeInfo time, Engine engine) {
        // TODO: maybe call init on all scenes?
        initGame(time, engine);
        onEnter(time, engine, sceneCurrent);
    }
    public void deinit(TimeInfo time, Engine engine) {

        // TODO: maybe call deinit on all scenes?

        onExit(time, engine, sceneCurrent);
        deinitGame(time, engine);
    }

    void initGame(TimeInfo time, Engine engine) {
        engine.getGraphicsEngine().setLogicalResolution(
                GameConstants.RESOLUTION
        );
        engine.getGraphicsEngine().setClip(new Rect4_i16(
                Vector2_i16.makeZero(),
                GameConstants.RESOLUTION
        ));
        loadAssets(engine);

        scenePause.init();
    }
    void deinitGame(TimeInfo time, Engine engine) {
        unloadAssets(engine);
    }

    static class SampleSerializable implements Serializable {
        public int coins = 50;
        public double distance = 200.0;
        public String name = "calaboncio";
    }
    void loadAssets(Engine engine) {
        var graphics = engine.getGraphicsEngine();
        try {
            constants.generalDefaultFontId = graphics.createFont(GameConstants.GENERAL_DEFAULT_FONT_PATH);
        } catch (FileNotFoundException e) {
            System.out.println("[Game.loadAssets] loading `GENERAL_DEFAULT_FONT_PATH`: " + e.getMessage());
            System.exit(1);
        }

        try {
            for (int i = 0; i < GameConstants.GENERAL_IMAGE_PARALLAX_PATHS.length; ++i) {
                constants.generalImageParallaxIds[i] = graphics.createTexture(GameConstants.GENERAL_IMAGE_PARALLAX_PATHS[i]);
            }
        } catch (FileNotFoundException e) {
            System.out.println("[Game.loadAssets] loading `GENERAL_IMAGE_PARALLAX_PATHS`: " + e.getMessage());
            System.exit(1);
        }

        try {
            constants.generalImageMiscPlapPlapId = graphics.createTexture(GameConstants.GENERAL_IMAGE_MISC_PLAP_PLAP_PATH);
            constants.generalImageMiscScolipedeId = graphics.createTexture(GameConstants.GENERAL_IMAGE_MISC_SCOLIPEDE_PATH);
            constants.gameImagePauseButtonId = graphics.createTexture(GameConstants.GAME_IMAGE_PAUSE_BUTTON_PATH);
        } catch (FileNotFoundException e) {
            System.out.println("[Game.loadAssets] loading `GENERAL_IMAGE_MISC_*`: " + e.getMessage());
            System.exit(1);
        }
        ///Sonidos
        try {
            constants.gameDeathSoundId = engine.getAudioEngine().createSound(GameConstants.GAME_SOUND_DEATH_PATH, 0);
            constants.gameWinSoundId = engine.getAudioEngine().createSound(GameConstants.GAME_SOUND_WIN_PATH, 1);
            constants.pressButtonSoundId = engine.getAudioEngine().createSound(GameConstants.PRESS_BUTTON_PATH, 2);
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }

        // XXX: test new engine functionality
        var out = engine.getFileSystemEngine().openWriteFromDisk("sample.txt", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        var data = new SampleSerializable();
        // TODO: test mapper
        ObjectMapper mapper = new ObjectMapper();
        try (ObjectOutputStream serializer = new ObjectOutputStream(out.get())) {
            serializer.writeObject(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // try (PrintWriter printWriter = new PrintWriter(out.get())) {
        //     printWriter.println("popipopipopopipo");
        // }

        var file = engine.getFileSystemEngine().openReadFromDisk("sample.txt", StandardOpenOption.READ);
        try (ObjectInputStream serializer = new ObjectInputStream(file.get())) {
            data = (SampleSerializable) serializer.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        System.out.println(data.coins);
        System.out.println(data.distance);
        System.out.println(data.name);

        // Scanner scanner = new Scanner(file.get()).useDelimiter("\\A");
        // String text = scanner.hasNext() ? scanner.next() : "";
        // System.out.println(text);


        System.out.println(engine.getFileSystemEngine().sha256("verdura"));

        engine.getMonetizationEngine().programPeriodicNotification(
                "REWARD_AVAILABLE",
                "Comida!",
                "Tienes comida disponible: berenjena",
                30.0
        );
    }
    void unloadAssets(Engine engine) {
        engine.getGraphicsEngine().destroyFont(constants.generalDefaultFontId);
    }

    @Override
    public void update(TimeInfo time, Engine engine) {
        GameSceneType sceneNext = GameSceneType.Self;
        switch (sceneCurrent){
            case Self:
                assert false : "error: invalid scene";
                break;
            case TitleMenu:
                sceneNext = sceneTitle.update(time, engine);
                break;
            case ChallengeMenu:
                sceneNext = sceneChallenge.update(time, engine);
                break;
            case GameInfinite:
                if (isGamePaused()) {
                    sceneNext = scenePause.update(time, engine);
                } else {
                    sceneNext = sceneInfinite.update(time, engine);
                }
                break;
            case GameScripted:
                if (isGamePaused()) {
                    sceneNext = scenePause.update(time, engine);
                } else {
                    sceneNext = sceneScripted.update(time, engine);
                }
                break;
            case EndMenu:
                sceneNext = sceneEnd.update(time, engine);
                break;
        }

        if (sceneNext != GameSceneType.Self) {
            onExit(time, engine, sceneCurrent);
            sceneCurrent = sceneNext;
            onEnter(time, engine, sceneCurrent);
        }
    }
    @Override
    public void prerender(TimeInfo time, Engine engine) {
        switch (sceneCurrent){
            case Self:
                assert false : "error: invalid scene";
                break;
            case TitleMenu:
                sceneTitle.prerender(time, engine);
                break;
            case ChallengeMenu:
                sceneChallenge.prerender(time, engine);
                break;
            case GameInfinite:
                sceneInfinite.prerender(time, engine);
                break;
            case GameScripted:
                sceneScripted.prerender(time);
                break;
            case EndMenu:
                sceneEnd.prerender(time, engine);
                break;
        }
        if (isGamePaused()) scenePause.prerender(time, engine);
    }
    @Override
    public void render(TimeInfo time, Engine engine) {
        switch (sceneCurrent){
            case Self:
                assert false : "error: invalid scene";
                break;
            case TitleMenu:
                sceneTitle.render(time, engine);
                break;
            case ChallengeMenu:
                sceneChallenge.render(time, engine);
                break;
            case GameInfinite:
                sceneInfinite.render(time, engine);
                break;
            case GameScripted:
                sceneScripted.render(time, engine);
                break;
            case EndMenu:
                sceneEnd.render(time, engine);
                break;
        }
        if (isGamePaused()) {
            scenePause.render(time, engine);
        }
    }

    void onEnter(TimeInfo time, Engine engine, GameSceneType type) {
        switch (type){
            case Self:
                assert false : "error: do not call this method with self parameter, deduce before calling who is the destination scene";
                break;
            case TitleMenu:
                sceneTitle.onEnter(time, engine);
                break;
            case ChallengeMenu:
                sceneChallenge.onEnter(time, engine);
                break;
            case GameInfinite:
                sceneInfinite.onEnter(time, engine);
                break;
            case GameScripted:
                var level = GameConstants.GAME_SCRIPTED_LEVELS[gameData.nextChallengeIndex];
                sceneScripted.onEnter(time, engine, level.courseParts, level.objectiveMeters, level.objectiveCoins);
                break;
            case EndMenu:
                sceneEnd.onEnter(time, engine, gameData);
                break;
        }
    }
    void onExit(TimeInfo time, Engine engine, GameSceneType type) {
        switch (type){
            case Self:
                assert false : "error: do not call this method with self parameter, deduce before calling who is the destination scene";
                break;
            case TitleMenu:
                sceneTitle.onExit(time, engine);
                break;
            case ChallengeMenu:
                sceneChallenge.onExit(time, engine);
                break;
            case GameInfinite:
                sceneInfinite.onExit(time, engine);
                break;
            case GameScripted:
                sceneScripted.onExit(time, engine);
                break;
            case EndMenu:
                sceneEnd.onExit(time, engine);
                break;
        }
    }
}