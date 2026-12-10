package com.nihongohomebase.game_javipackjoseride.game_scene;


import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.GraphicsEngine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Capsule;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Coins;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.LaserRay;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Missile;
import com.nihongohomebase.game_javipackjoseride.game_scene.course.Zappers;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.CoursePartDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.ObjectPool;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartLaserRayDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartMissileDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartZapperDescriptor;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Actualiza el simulador del reto en orden determinista.
 *
 * <p>Primero avanza el reloj y el fondo; después comprueba monedas,
 * peligros y jugador, y por último consume la entrada y actualiza al
 * jugador. Los objetos se recorren desde sus grupos reutilizables para
 * evitar crear entidades por fotograma. Una colisión devuelve
 * inmediatamente la pantalla final; las monedas desactivadas se reciclan
 * mediante {@link ObjectPool}.</p>
 */
public class GameSceneRunScripted {
    final GameConstants constants;
    final GameData gameData;
    int objectiveMeters = 0;
    int objectiveCoins = 0;
    CoursePartDescriptor[] courseParts = null;
    int nextWrite = 0;
    int nextRead = 0;

    final ObjectPool<Coins.Coin> coinsPool = new ObjectPool<>(new Coins.Coin[GameConstants.GAME_SCRIPTED_COIN_POOL_SIZE]);
    final ObjectPool<Zappers.Zapper> zappersPool = new ObjectPool<>(new Zappers.Zapper[GameConstants.GAME_SCRIPTED_DEFAULT_POOL_SIZE]);
    final ObjectPool<Missile> missilesPool = new ObjectPool<>(new Missile[GameConstants.GAME_SCRIPTED_DEFAULT_POOL_SIZE]);
    final ObjectPool<LaserRay> lasersPool = new ObjectPool<>(new LaserRay[GameConstants.GAME_SCRIPTED_DEFAULT_POOL_SIZE]);

    final ArrayList<Drawable> frameDrawList = new ArrayList<>(64);

    Player player = null;
    Parallax parallax = null;
    Drawable metersText = null;
    Drawable coinsText = null;
    Drawable pauseButtonTexture = null;
    Drawable progressBarBGRect = null;
    Drawable progressBarFGRect = null;

    int collectedCoins = 0;
    float timeSecondsElapsed = 0;
    float metersTraveled = 0;

    // int coursePartsAvailableToSpawn() {
    //     assert nextRead <= nextWrite;
    //     return nextWrite - nextRead;
    // }

    /**
     * Crea una partida de reto con sus constantes y datos persistentes.
     *
     * @param constants constantes y recursos compartidos del juego
     * @param gameData datos compartidos entre las escenas del juego
     */
    public GameSceneRunScripted(GameConstants constants, GameData gameData) {
        this.constants = constants;
        this.gameData = gameData;
    }

    /**
     * Inicializa el reto, sus objetivos, los grupos de objetos reutilizables y el fondo.
     *
     * @param time información temporal de la escena
     * @param engine motor que proporciona gráficos y entrada
     * @param courseParts eventos ordenados que componen el recorrido del reto
     * @param objectiveMeters distancia que se debe recorrer para completar el reto
     * @param objectiveCoins cantidad de monedas que se debe recoger para completar el reto
     */
    public void onEnter(TimeInfo time, Engine engine, CoursePartDescriptor[] courseParts, int objectiveMeters, int objectiveCoins) {
        resetProgress();
        var graphics = engine.getGraphicsEngine();
        this.courseParts = courseParts;
        this.objectiveMeters = objectiveMeters;
        this.objectiveCoins = objectiveCoins;
        gameData.lastLevelObjectiveMeters = objectiveMeters;
        gameData.lastLevelObjectiveCoins = objectiveCoins;
        graphics.setClearColor(GameConstants.GAME_CLEAR_COLOR);

        coinsPool.getObjects().replaceAll(ignored -> new Coins.Coin());
        initLaserPool(time, lasersPool.getObjects(), graphics, constants);
        initZapperPool(zappersPool.getObjects());
        initMissilePool(time, missilesPool.getObjects(), constants);

        player = new Player();
        parallax = new Parallax(
                engine,
                constants.generalImageParallaxIds,
                new Vector2_i16(-GameConstants.RESOLUTION.x, (short)0),
                Vector2_i16.makeZero(),
                Vector2_i16.createFrom(GameConstants.RESOLUTION),
                time.secondsSinceStartF64(),
                50.0,
                0.5
        );
        metersText = Drawable.fromText(Text.createFromPivot(
                constants.generalDefaultFontId,
                new Vector2_i16(GameConstants.RESOLUTION.x - 450, 100),
                FontStyle.CreateBold(64),
                "0 m"
        ), DrawingParameters.withFill(Color4_u8.createFrom(GameConstants.GAME_TEXT_METERS_COLOR)));
        coinsText = Drawable.fromText(Text.createFromPivot(
                constants.generalDefaultFontId,
                new Vector2_i16(GameConstants.RESOLUTION.x - 450, 20),
                FontStyle.CreateBold(64),
                "Coins: 0"
        ), DrawingParameters.withFill(Color4_u8.createFrom(GameConstants.GAME_TEXT_COINS_COLOR)));
        pauseButtonTexture = Drawable.fromTexture(
                new Texture(
                        constants.gameImagePauseButtonId,
                        new Rect4_i16(
                                new Vector2_i16(2200,0),
                                new Vector2_i16(200,200)
                        ),
                        new Rect4_i16(
                                new Vector2_i16(0, 0),
                                graphics.getTextureSize(constants.gameImagePauseButtonId)
                        )
                ),
                DrawingParameters.withFill(Color4_u8.makeWhite())
        );
        Vector2_i16 progressBarPivot = new Vector2_i16((short)(GameConstants.RESOLUTION.x * 0.25), (short)(GameConstants.RESOLUTION.y * 0.025));
        progressBarBGRect = Drawable.fromRoundRect(new Rect4_i16(
                progressBarPivot, new Vector2_i16((int)(GameConstants.RESOLUTION.x * 0.5), 40)
            ), DrawingParameters.withFill(Color4_u8.createFrom(GameConstants.GAME_PROGRESS_BAR_BG_COLOR)), (short)10
        );
        progressBarFGRect = Drawable.fromRoundRect(new Rect4_i16(
                        progressBarPivot, new Vector2_i16(0, 40)
                ), DrawingParameters.withFill(Color4_u8.createFrom(GameConstants.GAME_PROGRESS_BAR_FG_COLOR)), (short)10
        );
    }

    /** Reinicia índices, contadores y tiempos para comenzar el recorrido desde cero. */
    void resetProgress() {
        nextWrite = 0;
        nextRead = 0;
        collectedCoins = 0;
        timeSecondsElapsed = 0;
        metersTraveled = 0;
    }

    /** Inicializa todos los láseres del grupo reutilizable con recursos compartidos. */
    static void initLaserPool(TimeInfo time, ArrayList<LaserRay> lasers, GraphicsEngine graphics, GameConstants constants) {
        lasers.replaceAll(ignored -> LaserRay.createLaserRay(
                time.secondsSinceStartF64(),
                3.0, 2.0,
                0, 200, 200, Color4_u8.createFrom(GameConstants.GAME_LASER_RAY_COLOR)
        ));
    }
    /** Inicializa los zappers del grupo reutilizable con geometría inactiva. */
    static void initZapperPool(ArrayList<Zappers.Zapper> zappers) {
         zappers.replaceAll(ignored -> new Zappers.Zapper(
                    new Capsule(Vector2_i16.makeZero(), Vector2_i16.makeZero(), (short)0),
                    Color4_u8.createFrom(GameConstants.GAME_ZAPPER_ENDPOINT_COLOR),
                    Color4_u8.createFrom(GameConstants.GAME_ZAPPER_LINE_COLOR),
                    GameConstants.GAME_ZAPPER_STROKE, 0.0, 0.5
         ));
    }
    /** Inicializa los misiles del grupo reutilizable con valores gráficos predeterminados. */
    static void initMissilePool(TimeInfo time, ArrayList<Missile> missiles, GameConstants constants) {
        missiles.replaceAll(ignored -> new Missile(
                    time.secondsSinceStartF64(),
                    3.0,
                    new Vector2_i16(1000, 500),
                    (short)50, (short)80, (short)-1000,
                    new Rect4_i16(new Vector2_i16(1000, 350), new Vector2_i16(200, 200)),
                    Color4_u8.createFrom(GameConstants.GAME_MISSILE_BODY_COLOR),
                    Color4_u8.createFrom(GameConstants.GAME_MISSILE_HEAD_COLOR),
                    Color4_u8.createFrom(GameConstants.GAME_MISSILE_WARNING_COLOR),
                    constants.generalDefaultFontId, FontStyle.CreatePlain(64)
        ));
    }

    /**
     * Finaliza el reto; los objetos conservan sus recursos para su reutilización.
     *
     * @param time información temporal de la escena
     * @param engine motor del juego
     */
    public void onExit(TimeInfo time, Engine engine) {
        coinsPool.reset();
        zappersPool.reset();
        missilesPool.reset();
        lasersPool.reset();
        courseParts = null;

        player = null;
        parallax = null;
        coinsText = null;
        metersText = null;
        pauseButtonTexture = null;

        progressBarBGRect = null;
        progressBarFGRect = null;
    }

    /**
     * Actualiza el curso y los objetos, evalúa los objetivos y decide si termina el reto.
     *
     * @param time información temporal del fotograma
     * @param engine motor que proporciona entrada y gráficos
     * @return escena a la que debe cambiar el juego
     */
    public GameSceneType update(TimeInfo time, Engine engine) {
        updatePush();
        GameSceneType resultLogic = updateUsed(time, engine);
        GameSceneType resultCourse = updatePop(time);
        updateFree(time);

        boolean exitToEndScreen = resultLogic == GameSceneType.EndMenu || resultCourse == GameSceneType.EndMenu;
        if (objectiveCoins <= collectedCoins && objectiveMeters <= metersTraveled) {
            engine.getAudioEngine().playSound(constants.gameWinSoundId, 1.0, 1.0, 0, false, 1.0);
            gameData.lastLevelWasVictory = true;
            exitToEndScreen = true;
        }

        if (exitToEndScreen) {
            gameData.lastLevelMeters = (int)metersTraveled;
            gameData.lastLevelCoins = collectedCoins;
            gameData.previousGameType = GameSceneType.GameScripted;

            gameData.maxCoinsRecord = Math.max(gameData.maxCoinsRecord, collectedCoins);
            gameData.maxMetersRecord = Math.max(gameData.maxMetersRecord, (int)metersTraveled);
            return GameSceneType.EndMenu;
        } else {
            return GameSceneType.Self;
        }
    }

    /** Actualiza objetos activos y jugador, y detecta colisiones con peligros. */
    GameSceneType updateUsed(TimeInfo time, Engine engine) {
        float dt = time.secondsDeltaTimeF32();
        float levelSpeed = getLevelSpeed();
        timeSecondsElapsed += dt;
        metersTraveled += getLevelSpeedMetersPerSecond() * dt;
        // System.out.printf("[GameSceneRunScripted.updateUsed] seconds: %f metersTraveled: %f\n", timeSecondsElapsed, metersTraveled);

        parallax.update(time);
        for (Coins.Coin coin : coinsPool.usedList()) {
            if (coin.collides(player.getCircle())) {
                coin.deactivate();
                ++collectedCoins;
            }
            coin.update(dt, levelSpeed);
        }
        for (Zappers.Zapper zapper : zappersPool.usedList()) {
            if (zapper.collides(player.getCircle())) {
                gameData.lastLevelWasVictory = false;
                engine.getAudioEngine().playSound(constants.gameDeathSoundId, 1.0, 1.0, 0, false, 1.0);
                return GameSceneType.EndMenu;
            }
            zapper.update(dt, levelSpeed);
        }
        for (LaserRay laserRay : lasersPool.usedList()) {
            if (laserRay.collides(time, player.getCircle())) {
                gameData.lastLevelWasVictory = false;
                engine.getAudioEngine().playSound(constants.gameDeathSoundId, 1.0, 1.0, 0, false, 1.0);
                return GameSceneType.EndMenu;
            }
        }
        for (Missile missile : missilesPool.usedList()) {
            if (missile.collides(player.getCircle())) {
                gameData.lastLevelWasVictory = false;
                engine.getAudioEngine().playSound(constants.gameDeathSoundId, 1.0, 1.0, 0, false, 1.0);
                return GameSceneType.EndMenu;
            }
            missile.update(time);
        }


        var input = engine.getInputEngine();
        InputEvent event = InputEvent.makeNone();
        while (input.count() > 0) {
            input.pop(event);
            switch (event.getType()) {
                case InputEventTypeNone:
                case InputEventTypeTouchMove:
                    break;
                case InputEventTypeTouchUp:
                    var pauseButtonRect = pauseButtonTexture.getTexture().destination;
                    if (pauseButtonRect.contains(event.getPosition())) {
                        engine.getAudioEngine().playSound(constants.pressButtonSoundId, 1.0, 1.0, 0, false, 1.0);

                        gameData.isGamePaused = true;
                    }
                    player.setMoveUp(false);
                    break;
                case InputEventTypeTouchDown:
                    player.setMoveUp(true);
                    break;
            }
        }
        player.update(time.secondsDeltaTimeF32());

        return GameSceneType.Self;
    }


    /**
     * Prepara para el siguiente dibujo los peligros activos con animación temporal.
     *
     * @param time información temporal de la escena
     */
    public void prerender(TimeInfo time) {
        for (Zappers.Zapper zapper : zappersPool.usedList()) {
            zapper.prerender();
        }
        for (LaserRay laserRay : lasersPool.usedList()) {
            laserRay.prerender(time);
        }
        for (Missile missile : missilesPool.usedList()) {
            missile.prerender(time);
        }

        double objectiveCompletion = Math.min(
                (collectedCoins + 1) / (double)(objectiveCoins + 1), (metersTraveled + 1) / ((double)objectiveMeters + 1)
        );
        short maxSize = progressBarBGRect.getRect().size.x;
        progressBarFGRect.getRect().size.x = (short)(maxSize * objectiveCompletion);

        coinsText.getText().text = String.format(Locale.ENGLISH, "Coins: %d", collectedCoins);
        metersText.getText().text = String.format(Locale.ENGLISH, "%d m", (int)metersTraveled);
    }
    /**
     * Construye la lista de dibujo del fotograma y representa el curso y sus objetos activos.
     *
     * @param time información temporal de la escena
     * @param engine motor que dibuja la escena
     */
    public void render(TimeInfo time, Engine engine) {
        frameDrawList.clear();
        parallax.appendToDrawList(frameDrawList);
        var graphics = engine.getGraphicsEngine();

        for (Coins.Coin coin : coinsPool.usedList()) {
            coin.appendToDrawList(frameDrawList);
        }
        for (Zappers.Zapper zapper : zappersPool.usedList()) {
            zapper.appendToDrawList(frameDrawList);
        }
        for (LaserRay laserRay : lasersPool.usedList()) {
            laserRay.appendToDrawList(frameDrawList);
        }
        for (Missile missile : missilesPool.usedList()) {
            missile.appendToDrawList(frameDrawList);
        }

        player.appendToDrawList(frameDrawList);
        frameDrawList.add(metersText);
        frameDrawList.add(coinsText);
        frameDrawList.add(pauseButtonTexture);
        frameDrawList.add(progressBarBGRect);
        frameDrawList.add(progressBarFGRect);
        GraphicsStrategy.renderScene(graphics,frameDrawList);
    }


    /** Avanza hasta el siguiente elemento del curso que ya debe entrar en pantalla. */
    void updatePush() {
        while (nextWrite < courseParts.length && courseParts[nextWrite].metersTimestamp <= metersTraveled) {
            ++nextWrite;
        }
    }
    /** Genera los elementos pendientes del curso cuando hay espacio en sus grupos. */
    GameSceneType updatePop(TimeInfo time) {
        while (nextRead < nextWrite) {
            var descriptor = courseParts[nextRead];
            switch (descriptor.getType()) {
                case None:
                    break;
                case Coin:
                    if (coinsPool.available() == 0) return GameSceneType.Self;
                    resetCoin(coinsPool.alloc(), descriptor.getCoinSpawnCentreY());
                    break;
                case Zapper:
                    if (zappersPool.available() == 0) return GameSceneType.Self;
                    resetZapper(zappersPool.alloc(), descriptor.getZapper());
                    break;
                case Laser:
                    if (lasersPool.available() == 0) return GameSceneType.Self;
                    resetLaser(lasersPool.alloc(), descriptor.getLaser(), time);
                    break;
                case Missile:
                    if (missilesPool.available() == 0) return GameSceneType.Self;
                    resetMissile(missilesPool.alloc(), descriptor.getMissile(), time);
                    break;
            }
            ++nextRead;
        }
        if (nextRead == nextWrite && nextWrite == courseParts.length) {
            return GameSceneType.EndMenu;
        } else {
            return GameSceneType.Self;
        }
    }
    /** Devuelve a los grupos reutilizables los objetos que ya han salido de pantalla. */
    void updateFree(TimeInfo time) {
        double now = time.secondsSinceStartF64();

        // XXX: reverse iter to avoid double freeing
        var coins = coinsPool.usedList();
        for (int i = coins.size() - 1; i >= 0; --i) {
            var coin = coins.get(i);
            if (!coin.isActive()) {
                coinsPool.free(coin);
            }
        }
        var zappers = zappersPool.usedList();
        for (int i = zappers.size() - 1; i >= 0; --i) {
            var zapper = zappers.get(i);
            if (!zapper.isActive()) {
                zappersPool.free(zapper);
            }
        }
        var lasers = lasersPool.usedList();
        for (int i = lasers.size() - 1; i >= 0; --i) {
            var laserRay = lasers.get(i);
            if (!laserRay.isActive(now)) {
                lasersPool.free(laserRay);
            }
        }
        var missiles = missilesPool.usedList();
        for (int i = missiles.size() - 1; i >= 0; --i) {
            var missile = missiles.get(i);
            var rect = missile.getWarningRect();
            boolean active = rect.pivot.x + rect.size.x >= 0;
            if (!active) {
                missilesPool.free(missile);
            }
        }
    }


    // TODO!
    /** Calcula la velocidad horizontal actual según el tiempo transcurrido. */
    public float getLevelSpeed(){
        return (float)(
                GameConstants.GAME_DEFAULT_LEVEL_SPEED_BASE +
                        (GameConstants.GAME_DEFAULT_MAX_SPEED - GameConstants.GAME_DEFAULT_LEVEL_SPEED_BASE) * timeSecondsElapsed
                        / (timeSecondsElapsed + GameConstants.GAME_DEFAULT_HALF_TIME)
        );
    }
    /** Convierte la velocidad del juego a metros por segundo para medir el objetivo. */
    public float getLevelSpeedMetersPerSecond() {
        return getLevelSpeed() * 0.01f;
    }

    /** Coloca una moneda reutilizada fuera del borde derecho, a la altura indicada. */
    static void resetCoin(Coins.Coin coin, short spawnCentreY) {
        coin.deactivate();
        coin.activate(GameConstants.RESOLUTION.x + coin.getRadius(), spawnCentreY);
    }
    /** Reinicia un misil con su descriptor y coordenadas iniciales del reto. */
    static void resetMissile(Missile missile, CoursePartMissileDescriptor descriptor, TimeInfo time) {
        missile.reset(time.secondsSinceStartF64(), descriptor, GameConstants.RESOLUTION.x, (short)-200);
    }
    /** Reinicia el temporizador y la geometría de un láser reutilizado. */
    static void resetLaser(LaserRay laser, CoursePartLaserRayDescriptor descriptor, TimeInfo time) {
        laser.reset(time.secondsSinceStartF64(), descriptor);
    }
    /** Reinicia y activa un zapper reutilizado fuera del borde derecho. */
    static void resetZapper(Zappers.Zapper zapper, CoursePartZapperDescriptor descriptor) {
        // implicit activate
        zapper.reset(descriptor, (short)(GameConstants.RESOLUTION.x + descriptor.length), true);
    }
}
