package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;

import java.util.Arrays;

public class GameScenePause {
    final GameConstants constants;
    final GameData gameData;
    Drawable[] drawables = new Drawable[0];
    enum DrawableIndex {
        BACKGROUND_RECT,
        BUTTON_PLAY,
        BUTTON_EXIT,
        BUTTON_PLAY_TEXT,
        BUTTON_EXIT_TEXT,
        TITLE_TEXT,
        DRAWABLE_INDEX_COUNT
    }
    public GameScenePause(GameConstants constants, GameData gameData) {
        this.constants = constants;
        this.gameData = gameData;
        this.drawables = new Drawable[DrawableIndex.DRAWABLE_INDEX_COUNT.ordinal()];
    }

    public void init() {
        ///Fondo traslucido
        this.drawables[DrawableIndex.BACKGROUND_RECT.ordinal()] = Drawable.fromRect(
                new Rect4_i16(new Vector2_i16(0,0), new Vector2_i16(GameConstants.RESOLUTION.x,GameConstants.RESOLUTION.y)),
                DrawingParameters.withFill(Color4_u8.fromComponents(255, 255,255,100))
        );

        ///Boton Juego
        this.drawables[DrawableIndex.BUTTON_PLAY.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(710, 600), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(238, 212,244,255)),
                (short)50
        );
        ///Boton Retos
        this.drawables[DrawableIndex.BUTTON_EXIT.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(710, 850), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(109,231,194,255)),
                (short)50
        );
        ///Texto EN PAUSA
        this.drawables[DrawableIndex.TITLE_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromPivot(
                        constants.generalDefaultFontId, // engine.createFont,
                        new Vector2_i16((GameConstants.RESOLUTION.x/2) - (GameConstants.RESOLUTION.x/4), GameConstants.RESOLUTION.y/4),
                        FontStyle.CreateBold(152),
                        "EN PAUSA"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(251,92,145,255))
        );
        /// Texto boton JUGAR
        this.drawables[DrawableIndex.BUTTON_PLAY_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        drawables[DrawableIndex.BUTTON_PLAY.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "VOLVER"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(251,92,145,255))
        );
        /// Texto boton SALIR
        this.drawables[DrawableIndex.BUTTON_EXIT_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        drawables[DrawableIndex.BUTTON_EXIT.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "SALIR"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(22, 95, 84,255))
        );
    }

    public void onEnter(TimeInfo time, Engine engine){
        var render = engine.getGraphicsEngine();
        render.setClearColor(Color4_u8.fromComponents(36,37,31,255));
    }

    public void onExit(TimeInfo time, Engine engine) {

    }

    public GameSceneType update(TimeInfo time, Engine engine) {
        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            System.out.printf("[SceneRideMain:update] event of type: %s at (%d, %d)\n", event.getType(), event.getPosition().x, event.getPosition().y);
            switch (event.getType()) {
                case InputEventTypeNone:
                    break;
                case InputEventTypeTouchUp:
                    if (drawables[DrawableIndex.BUTTON_PLAY.ordinal()].getRect().contains(event.getPosition())) {
                        System.out.printf("Pasa a juego");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        //Cambia a escena de juego
                        gameData.isGamePaused = (false);
                    }
                    if (drawables[DrawableIndex.BUTTON_EXIT.ordinal()].getRect().contains(event.getPosition())) {
                        System.out.printf("Pasa a titulo");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        //Cambia a escena de juego
                        gameData.isGamePaused = (false);
                        return GameSceneType.TitleMenu;
                    }
                    break;
                case InputEventTypeTouchDown:
                    break;
                case InputEventTypeTouchMove:
                    break;
            }
        }


        return GameSceneType.Self;
    }

    public void prerender(TimeInfo time, Engine engine) {
        ///PASS
    }

    public void render(TimeInfo time, Engine engine) {
        var render = engine.getGraphicsEngine();
        GraphicsStrategy.renderScene(render, Arrays.asList(drawables));
    }
}
