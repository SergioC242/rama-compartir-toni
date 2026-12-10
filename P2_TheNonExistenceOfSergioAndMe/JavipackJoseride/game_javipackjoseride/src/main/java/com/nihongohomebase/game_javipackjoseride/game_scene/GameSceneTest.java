package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import java.io.FileNotFoundException;
import java.util.Arrays;

public class GameSceneTest {
    Drawable[] drawables = new Drawable[0];
    final GraphicsStrategy painter = new GraphicsStrategy();

    /**
     * Construye los elementos gráficos y de audio usados para probar el motor.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos y audio
     */
    public void onEnter(final TimeInfo time, final Engine engine) {
        this.drawables = new Drawable[6];
        this.drawables[0] = Drawable.fromRect(
                new Rect4_i16(Vector2_i16.makeZero(), new Vector2_i16(2400, 1080)),
                DrawingParameters.withFill(Color4_u8.makeRed())
        );

        this.drawables[1] = Drawable.fromCircle(
                new Circle3_i16(new Vector2_i16(500, 500), 200),
                DrawingParameters.withFill(Color4_u8.makeYellow())
        );
        this.drawables[2] = Drawable.fromRect(
                new Rect4_i16(new Vector2_i16(500, 1080 - 50), new Vector2_i16(250, 250)),
                DrawingParameters.withFill(Color4_u8.makeGreen())
        );
        this.drawables[3] = Drawable.fromRect(
                new Rect4_i16(Vector2_i16.makeZero(), new Vector2_i16(800, 100)),
                DrawingParameters.withFill(Color4_u8.makeCyan())
        );
        long font = Long.MAX_VALUE;
        try {
            font = engine.getGraphicsEngine().createFont("/font/Zen_Old_Mincho/ZenOldMincho-Regular.ttf");
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        this.drawables[4] = Drawable.fromText(
                Text.createFromRect(
                        font, // engine.createFont,
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                new Vector2_i16(800, 100)
                        ),
                        FontStyle.CreateBold(38),
                        "アントニオ・カルボ・モラタ"
                        // "Antonio Calvo Morata"
                ),
                DrawingParameters.withFill(Color4_u8.makeBlack())
        );
        long texture = Long.MAX_VALUE;
        Vector2_i16 size = Vector2_i16.makeZero();
        try {
            texture = engine.getGraphicsEngine().createTexture("/image/plap-plap-plap-plap-get-gluten-get-gluten-get-gluten.png");
            size = engine.getGraphicsEngine().getTextureSize(texture);
            size.x /= 2;
            size.y /= 2;
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        this.drawables[5] = Drawable.fromTexture(
                new Texture(
                        texture,
                        new Rect4_i16(
                                new Vector2_i16(500, 500),
                                new Vector2_i16(500, 500)
                        ),
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                size
                        )
                ),
                DrawingParameters.withFill(Color4_u8.makeBlue())
        );

        //long sound = Long.MAX_VALUE;
        try {
            testSound = engine.getAudioEngine().createSound("/sound/sfx-death-sound.wav", 0);
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }


        var render = engine.getGraphicsEngine();
        render.setClearColor(Color4_u8.makeBlue());
    }
    long testSound;
    /**
     * Se ejecuta al salir de la escena de pruebas; queda reservado para limpieza futura.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void onExit(TimeInfo time, Engine engine) {
        // TODO
    }

    /**
     * Procesa la entrada y reproduce el sonido al tocar la textura de prueba.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona la entrada y el audio
     */
    public void update(TimeInfo time, Engine engine) {
        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            System.out.printf("[SceneRideMain:update] event of type: %s at (%d, %d)\n", event.getType(), event.getPosition().x, event.getPosition().y);
            switch (event.getType()) {
                case InputEventTypeNone:
                    break;
                case InputEventTypeTouchUp:
                    if (drawables[5].getTexture().destination.contains(event.getPosition())) {
                        engine.getAudioEngine().playSound(testSound, 1.0, 1.0, 0, false, 1.0);
                    }
                    break;
                case InputEventTypeTouchDown:
                    break;
                case InputEventTypeTouchMove:
                    break;
            }
        }
    }
    /**
     * Realiza tareas previas al dibujo; la escena de prueba no requiere ninguna.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void prerender(TimeInfo time, Engine engine) {
        // Pass
    }
    /**
     * Dibuja las figuras y recursos configurados para la prueba.
     *
     * @param time información temporal de la escena
     * @param engine motor que dibuja la escena
     */
    public void render(TimeInfo time, Engine engine) {
        var render = engine.getGraphicsEngine();
        this.painter.renderScene(render, Arrays.asList(drawables));
    }
}
