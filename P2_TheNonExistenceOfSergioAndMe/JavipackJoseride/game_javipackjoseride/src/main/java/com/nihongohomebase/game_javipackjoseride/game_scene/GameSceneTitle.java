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
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import java.io.FileNotFoundException;
import java.util.Arrays;

public class GameSceneTitle {
    final GameConstants constants;
    Drawable[] drawables = new Drawable[0];

    //Drawables IDs
    enum DrawableIndex {
        BACKGROUND_IMG,
        BUTTON_AD,
        BUTTON_PLAY,
        BUTTON_CHALLENGE,
        TITLE_TEXT,
        AD_TEXT,
        PLAY_TEXT,
        CHALLENGE_TEXT,

        // TEST_LINE,
        DRAWABLE_INDEX_COUNT
    }
    /**
     * Crea el menú principal usando las constantes y recursos generales del juego.
     *
     * @param constants constantes y recursos compartidos del juego
     */
    public GameSceneTitle(GameConstants constants) {
        this.constants = constants;
    }

    long soundTestId = Long.MAX_VALUE;

    /**
     * Carga y configura el fondo, el título, los botones y el sonido del menú.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos, audio y entrada
     */
    public void onEnter(TimeInfo time, Engine engine) {

        this.drawables = new Drawable[DrawableIndex.DRAWABLE_INDEX_COUNT.ordinal()];
        ///Textura Fondo
        long texture = Long.MAX_VALUE;
        Vector2_i16 size = Vector2_i16.makeZero();
        try {
            texture = engine.getGraphicsEngine().createTexture("/image/scolipede.png");
            size = engine.getGraphicsEngine().getTextureSize(texture);
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        ///Drawable del fondo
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
        ///Boton anuncio
        this.drawables[DrawableIndex.BUTTON_AD.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(710, 350), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(255, 190, 92, 255)),
                (short)50
        );
        ///Boton Juego
        this.drawables[DrawableIndex.BUTTON_PLAY.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(710, 600), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(238, 212,244,255)),
                (short)50
        );
        ///Boton Retos
        this.drawables[DrawableIndex.BUTTON_CHALLENGE.ordinal()] = Drawable.fromRoundRect(
                new Rect4_i16(new Vector2_i16(710, 850), new Vector2_i16(1000, 200)),
                DrawingParameters.withFill(Color4_u8.fromComponents(109,231,194,255)),
                (short)50
        );
        ///Texto de titulo
        this.drawables[DrawableIndex.TITLE_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromPivot(
                        constants.generalDefaultFontId, // engine.createFont,
                        new Vector2_i16((GameConstants.RESOLUTION.x/2) - (GameConstants.RESOLUTION.x/4), GameConstants.RESOLUTION.y/4),
                        FontStyle.CreateBold(152),
                        "Javipack Joseride"
                        // "Antonio Calvo Morata"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(251,92,145,255))
        );
        // Texto boton ANUNCIO
        this.drawables[DrawableIndex.AD_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        drawables[DrawableIndex.BUTTON_AD.ordinal()].getRect(),
                        FontStyle.CreateBold(80),
                        "VER ANUNCIO"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(105, 61, 20, 255))
        );
        // Texto boton JUGAR
        this.drawables[DrawableIndex.PLAY_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        drawables[DrawableIndex.BUTTON_PLAY.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "JUGAR"
                        ),
                DrawingParameters.withFill(Color4_u8.fromComponents(251,92,145,255))
        );
        // Texto boton RETOS
        this.drawables[DrawableIndex.CHALLENGE_TEXT.ordinal()] = Drawable.fromText(
                Text.createFromRect(
                        constants.generalDefaultFontId,
                        drawables[DrawableIndex.BUTTON_CHALLENGE.ordinal()].getRect(),
                        FontStyle.CreateBold(100),
                        "RETOS"
                ),
                DrawingParameters.withFill(Color4_u8.fromComponents(22, 95, 84,255))
        );

        // this.drawables[DrawableIndex.TEST_LINE.ordinal()] = Drawable.fromPolyline(new Vector2_i16[]{
        //                 new Vector2_i16(0, 0),
        //                 new Vector2_i16(GameConstants.RESOLUTION.x, GameConstants.RESOLUTION.y),
        //                 new Vector2_i16(GameConstants.RESOLUTION.x, 0),
        //                 new Vector2_i16(0, GameConstants.RESOLUTION.y),
        //         },
        //         DrawingParameters.withBorderAndStroke(Color4_u8.makeRed(), (byte)50)
        // );

        var render = engine.getGraphicsEngine();
        render.setClearColor(Color4_u8.fromComponents(36,37,31,255));
    }
    /**
     * Finaliza la escena al salir; actualmente no necesita liberar recursos.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void onExit(TimeInfo time, Engine engine) {

    }

    /**
     * Atiende las pulsaciones y selecciona el juego infinito, los retos o esta escena.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona entrada y audio
     * @return escena a la que debe cambiar el juego
     */
    public GameSceneType update(TimeInfo time, Engine engine) {
        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            // System.out.printf("[SceneRideMain:update] event of type: %s at (%d, %d)\n", event.getType(), event.getPosition().x, event.getPosition().y);
            switch (event.getType()) {
                case InputEventTypeNone:
                    break;
                case InputEventTypeTouchUp:
                    if (drawables[DrawableIndex.BUTTON_AD.ordinal()].getRect().contains(event.getPosition())) {
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        engine.getMonetizationEngine().rewardedAd();
                        break;
                    }
                    if (drawables[DrawableIndex.BUTTON_PLAY.ordinal()].getRect().contains(event.getPosition())) {
                        // System.out.printf("Pasa a juego");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        //Cambia a escena de juego
                        return GameSceneType.GameInfinite;
                    }
                    if (drawables[DrawableIndex.BUTTON_CHALLENGE.ordinal()].getRect().contains(event.getPosition())) {
                        // System.out.printf("Pasa a reto");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        //Cambia a escena de retos
                        return GameSceneType.ChallengeMenu;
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
     * Ejecuta las tareas previas al dibujo; el menú no requiere ninguna.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void prerender(TimeInfo time, Engine engine) {
         // Pass
    }

    /**
     * Dibuja los elementos del menú principal.
     *
     * @param time información temporal de la escena
     * @param engine motor que dibuja la escena
     */
    public void render(TimeInfo time, Engine engine) {
        var render = engine.getGraphicsEngine();
        GraphicsStrategy.renderScene(render, Arrays.asList(drawables));
    }
}
