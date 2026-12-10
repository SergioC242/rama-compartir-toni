package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import java.io.FileNotFoundException;
import java.util.Arrays;

public class GameSceneEndMenu {
    GameConstants constants;
    GameData gameData = new GameData();
    Drawable[] drawables = new Drawable[0];
    final GraphicsStrategy painter = new GraphicsStrategy();

    //Drawables IDs
    enum DrawableIndex {
        BACKGROUND_IMG,
        END_TEXT,
        REPLAY_BUTTON,
        REPLAY_BUTTON_TEXT,
        EXIT_BUTTON,
        EXIT_BUTTON_TEXT,
        DISTANCE_TEXT,
        COINS_TEXT,
        DRAWABLE_INDEX_COUNT
    }
    public GameSceneEndMenu(GameConstants constants) {
        this.constants = constants;
    }
    /**
     * Prepara la pantalla final con el resultado, la distancia y las monedas obtenidas.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos
     * @param gameData datos de la partida
     */
    public void onEnter(TimeInfo time, Engine engine, GameData gameData) {
        this.gameData = gameData;
        this.drawables = new Drawable[DrawableIndex.DRAWABLE_INDEX_COUNT.ordinal()];

        //Textura Fondo
        long texture = Long.MAX_VALUE;
        Vector2_i16 size = Vector2_i16.makeZero();
        try {
            texture = engine.getGraphicsEngine().createTexture("/image/scolipede.png");
            size = engine.getGraphicsEngine().getTextureSize(texture);
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        //Drawable del fondo
        this.drawables[DrawableIndex.BACKGROUND_IMG.ordinal()] = Drawable.fromTexture(
                new Texture(
                        texture,
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                new Vector2_i16(GameConstants.RESOLUTION.x, GameConstants.RESOLUTION.y)
                        ),
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                size
                        )
                ),
                DrawingParameters.withFill(Color4_u8.makeWhite())
        );

        //Fuente titulo
        long font = Long.MAX_VALUE;
        try {
            font = engine.getGraphicsEngine().createFont("/font/Zen_Old_Mincho/ZenOldMincho-Regular.ttf");
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        //Drawable titulo
        if(gameData.previousGameType == GameSceneType.GameInfinite) { // El juego anterior era infinito
            this.drawables[DrawableIndex.END_TEXT.ordinal()] = Drawable.fromText(
                    Text.createFromPivot(
                            font, // engine.createFont,
                            new Vector2_i16(100, 100),
                            FontStyle.CreateBold(152),
                            "FIN DEL JUEGO"
                    ),
                    DrawingParameters.withFill(Color4_u8.fromComponents(150, 150, 150, 255))
            );
        }
        else{ //El juego anterior era un reto y...
            if(gameData.lastLevelWasVictory){ //... fue completado
                this.drawables[DrawableIndex.END_TEXT.ordinal()] = Drawable.fromText(
                        Text.createFromPivot(
                                font, // engine.createFont,
                                new Vector2_i16(100, 100),
                                FontStyle.CreateBold(152),
                                "RETO COMPLETADO"
                        ),
                        DrawingParameters.withFill(Color4_u8.fromComponents(50,255,50,255))
                );
            }
            else{ //... no fue completado
                this.drawables[DrawableIndex.END_TEXT.ordinal()] = Drawable.fromText(
                        Text.createFromPivot(
                                font, // engine.createFont,
                                new Vector2_i16(100, 100),
                                FontStyle.CreateBold(152),
                                "RETO FALLADO"
                        ),
                        DrawingParameters.withFill(Color4_u8.fromComponents(255,50,50,255))
                );
            }
        }

        //Drawable boton reintentar
        this.drawables[DrawableIndex.REPLAY_BUTTON.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(1300, 600), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(238, 212,244,255)),
                (short)50
        );
        //Drawable boton volver
        this.drawables[DrawableIndex.EXIT_BUTTON.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(1300, 850), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(238, 212,244,255)),
                (short)50
        );
        //Drawable texto boton reintentar
        this.drawables[DrawableIndex.REPLAY_BUTTON_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        font,
                        drawables[DrawableIndex.REPLAY_BUTTON.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "REINTENTAR"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(200,200,200,255))
        );
        //Drawable texto boton volver
        this.drawables[DrawableIndex.EXIT_BUTTON_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        font,
                        drawables[DrawableIndex.EXIT_BUTTON.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "VOLVER"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(200,200,200,255))
        );

        //Drawable texto distancia recorrida
        this.drawables[DrawableIndex.DISTANCE_TEXT.ordinal()] = Drawable.fromText(
                new Text(
                        font, // engine.createFont,
                        new Rect4_i16(
                                new Vector2_i16(100, 400),
                                new Vector2_i16(0, 0)
                        ),
                        FontStyle.CreateBold(120),
                        "Distancia: " + gameData.lastLevelMeters + " m"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(255,255,255,255))
        );

        //Drawable texto monedas recogidas
        this.drawables[DrawableIndex.COINS_TEXT.ordinal()] = Drawable.fromText(
                new Text(
                        font, // engine.createFont,
                        new Rect4_i16(
                                new Vector2_i16(100, 600),
                                new Vector2_i16(0, 0)
                        ),
                        FontStyle.CreateBold(120),
                        "Monedas: " + gameData.lastLevelCoins
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(255,255,255,255))
        );

        var render = engine.getGraphicsEngine();
        render.setClearColor(Color4_u8.fromComponents(36,37,31,255));
    }

    /**
     * Procesa las opciones de volver o reintentar y devuelve la escena seleccionada.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona la entrada del usuario
     * @return escena a la que debe cambiar el juego
     */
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
                    if (drawables[DrawableIndex.EXIT_BUTTON.ordinal()].getRect().contains(event.getPosition())) {
                        System.out.printf("Vuelve a pantalla de retos");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        return GameSceneType.TitleMenu;
                    }
                    if (drawables[DrawableIndex.REPLAY_BUTTON.ordinal()].getRect().contains(event.getPosition())) {
                        System.out.printf("Vuelve al reto");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        //Cambia a escena de juego
                        return gameData.previousGameType;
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

    /**
     * Finaliza la escena al abandonarla; actualmente no requiere acciones adicionales.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void onExit(TimeInfo time, Engine engine) {

    }

    /**
     * Realiza las tareas previas al dibujo; esta pantalla no necesita ninguna.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void prerender(TimeInfo time, Engine engine) {
        // Pass
    }

    /**
     * Dibuja la pantalla final y sus opciones.
     *
     * @param time información temporal de la escena
     * @param engine motor que dibuja la escena
     */
    public void render(TimeInfo time, Engine engine) {
        var render = engine.getGraphicsEngine();
        this.painter.renderScene(render, Arrays.asList(drawables));
    }
}
