package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Coins;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.HazardSpawner;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.LaserRay;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Missile;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Zappers;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import java.util.ArrayList;

public class GameSceneRunInfinite implements GameSceneRun {
    final GameData gameData;
    final GameConstants constants;
    float distance;
    Player player;
    Zappers zappers = null;
    Parallax parallax = null;

    Drawable pauseButton = null;
    final ArrayList<Drawable> drawables = new ArrayList<>();
    int coinCount;
    Coins coins;
    float elapsed = 0;
    HazardSpawner hazards;

    long deathSound = Long.MAX_VALUE;
    long winSound = Long.MAX_VALUE;

    /**
     * Crea una partida infinita con las constantes generales del juego.
     *
     * @param constants constantes y recursos compartidos del juego
     */
    public GameSceneRunInfinite(GameConstants constants, GameData gameData) {
        this.constants = constants;
        this.gameData = gameData;
    }
    Text coinText, distanceText;

    /**
     * Reinicia la partida y prepara jugador, fondo, monedas, obstáculos y HUD.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos y entrada
     */
    public void onEnter(TimeInfo time, Engine engine) {
        distance = 0;
        coinCount = 0;
        var render = engine.getGraphicsEngine();
        render.setClearColor(GameConstants.GAME_CLEAR_COLOR);
        parallax = new Parallax(
                engine,
                constants.generalImageParallaxIds,
                new Vector2_i16(-GameConstants.RESOLUTION.x, (short)0),
                Vector2_i16.makeZero(),
                Vector2_i16.createFrom(GameConstants.RESOLUTION),
                time.secondsSinceStartF64(),
                200.0,
                0.5
        );
        parallax.appendToDrawList(drawables);

        player = new Player();
        player.appendToDrawList(drawables);
        ///Drawable del boton pausa
        pauseButton = Drawable.fromTexture(
                new Texture(
                        constants.gameImagePauseButtonId,
                        new Rect4_i16(
                                new Vector2_i16(2200,0),
                                new Vector2_i16(200,200)
                        ),
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                render.getTextureSize(constants.gameImagePauseButtonId)
                        )
                ),
                DrawingParameters.withFill(Color4_u8.makeWhite())
        );
        drawables.add(pauseButton);
        coins = new Coins(this);
        for (int i = 0; i < coins.count(); i++) {
            this.drawables.add(coins.getDrawable(i));
        }

        zappers = new Zappers(this);
        for (int i = 0; i < zappers.count(); i++) zappers.getZapper(i).appendToDrawList(drawables);
        coinText = Text.createFromPivot(
                constants.generalDefaultFontId,
                new Vector2_i16(GameConstants.RESOLUTION.x - 450, 20),
                FontStyle.CreateBold(64),
                "Coins: 0"
        );
        drawables.add(Drawable.fromText(coinText,
                DrawingParameters.withFill(Color4_u8.makeYellow())));

        distanceText = Text.createFromPivot(
                constants.generalDefaultFontId,
                new Vector2_i16(GameConstants.RESOLUTION.x - 450, 100),
                FontStyle.CreateBold(64),
                "0 m"
        );
        drawables.add(Drawable.fromText(distanceText,
                DrawingParameters.withFill(Color4_u8.makeWhite())));

        hazards = new HazardSpawner(time, engine, constants);
        hazards.appendToDrawList(drawables);


    }
    /**
     * Finaliza la partida infinita; actualmente no necesita acciones de limpieza.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void onExit(TimeInfo time, Engine engine) {
        drawables.clear();

        // Liberar referencias a los objetos de la escena
        player = null;
        parallax = null;
        pauseButton = null;
        coins = null;
        zappers = null;
        hazards = null;

        coinText = null;
        distanceText = null;
    }

    /**
     * Procesa controles, actualiza el mundo y termina la partida si ocurre una colisión.
     *
     * @param time información temporal del fotograma
     * @param engine motor que proporciona entrada y gráficos
     * @return escena a la que debe cambiar el juego
     */
    public GameSceneType update(TimeInfo time, Engine engine) {
        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            //System.out.printf("[SceneRideMain:update] event of type: %s at (%d, %d)\n", event.getType(), event.getPosition().x, event.getPosition().y);
            switch (event.getType()) {
                case InputEventTypeNone:
                    break;
                case InputEventTypeTouchUp:
                    //player move up = false
                    player.setMoveUp(false);
                    break;
                case InputEventTypeTouchDown:
                    //donde este el boton de pause
                    Rect4_i16 rect = new Rect4_i16(pauseButton.getTexture().destination.pivot,
                            pauseButton.getTexture().destination.size);
                    if (rect.contains(event.getPosition())) {
                        System.out.printf("Juego Pausado");
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);
                        gameData.isGamePaused = (true);
                        //Cambia a escena de juego
                    }
                    else{
                        player.setMoveUp(true);
                    }
                    /*
                    if (drawables[0].getRect().contains(event.getPosition())) {
                        System.out.printf("Pasa a juego");
                        //Cambia a escena de juego
                    }
                    else{
                        //player move up = true
                    }
                    */
                    break;
                case InputEventTypeTouchMove:
                    break;
            }
        }

        float dt = time.secondsDeltaTimeF32();
        player.update(dt);
        zappers.update(dt);
        coins.update(dt);
        elapsed += dt;
        distance += getLevelSpeed() * dt;
        coinCount += coins.collect(player.getCircle());
        hazards.update(time);
        updateHud(dt);

        if (hazards.collides(time, player.getCircle()) || zappers.getCollision(player.getCircle())) {
            System.out.println("Player hit");
            gameData.lastLevelMeters = (getDistance()/100);
            gameData.lastLevelCoins = coinCount;

            if (gameData.lastLevelMeters > gameData.maxMetersRecord){
                engine.getAudioEngine().playSound(constants.gameWinSoundId, 1.0, 1.0, 0, false, 1.0);
            }
            else{
                engine.getAudioEngine().playSound(constants.gameDeathSoundId, 1.0, 1.0, 0, false, 1.0);
            }

            gameData.previousGameType = GameSceneType.GameInfinite;
            gameData.maxMetersRecord = Math.max(gameData.maxMetersRecord, getDistance() / 100);
            gameData.maxCoinsRecord = Math.max(gameData.maxCoinsRecord, coinCount);
            gameData.lastLevelWasVictory = false;
            return GameSceneType.EndMenu;
        }

        distance += getLevelSpeed() * dt;
        parallax.update(time);
        return GameSceneType.Self;
    }

    /** Actualiza los textos de monedas y distancia mostrados durante la partida. */
    private void updateHud(float t) {

        coinText.text = "Coins: " + coinCount;
        int d = getDistance() / 100;
        distanceText.text = d + " m";

    }

    /**
     * Actualiza los elementos que necesitan preparar su estado antes del dibujo.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void prerender(TimeInfo time, Engine engine) {
        zappers.prerender();
    }

    /**
     * Dibuja todos los elementos activos de la escena.
     *
     * @param time información temporal de la escena
     * @param painter motor que dibuja la escena
     */
    public void render(TimeInfo time, Engine painter) {
        var render = painter.getGraphicsEngine();
        GraphicsStrategy.renderScene(render, drawables);
    }

    @Override
    /** Calcula la velocidad del nivel, que aumenta gradualmente hasta su máximo. */
    public float getLevelSpeed(){
        return (float)(
                GameConstants.GAME_DEFAULT_LEVEL_SPEED_BASE +
                        (GameConstants.GAME_DEFAULT_MAX_SPEED - GameConstants.GAME_DEFAULT_LEVEL_SPEED_BASE) * elapsed
                / (elapsed + GameConstants.GAME_DEFAULT_HALF_TIME)
        );
    }
    /** Devuelve la distancia recorrida, truncada a metros enteros. */
    public int getDistance(){
        return (int)distance;
    }

    public GameData getGameData(){return gameData;}
}
