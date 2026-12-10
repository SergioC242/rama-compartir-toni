package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.Drawable;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameConstants;


import java.io.FileNotFoundException;
import java.util.List;
import java.util.Random;

public class HazardSpawner {
    static final double FIRST_DELAY = 10.0;
    static final double MIN_GAP = 2.0;
    static final double MAX_GAP = 8.0;

    //Variables de los laseres
    static final double LASER_WARNING = 2.0;
    static final double LASER_ACTIVE = 1.5;
    static final int LASER_HEIGHT = 200;

    //Variables de los misiles
    static final double MISSILE_WARNING = 1.5;
    static final short MISSILE_SPEED = -1200;
    static final short MISSILE_RADIUS = 50;
    static final short MISSILE_BODY = 80;
    static final int WARNING_SIZE = 100;
    static final int WARNING_MARGIN = 20;

    final LaserRay laser;
    final Missile missile;
    final Random random = new Random();

    boolean nextIsLaser = true;
    boolean missileActive = false;
    double nextSpawnTime;
    GameConstants constants;

    /**
     * Prepara un láser, un misil y el temporizador para generar peligros alternados.
     *
     * @param time información temporal para programar la primera aparición
     * @param engine motor que proporciona los recursos gráficos
     * @param c constantes y recursos compartidos del juego
     */
    public HazardSpawner(TimeInfo time, Engine engine, GameConstants c) {
        constants = c;
        long signTexture = Long.MAX_VALUE;
        Vector2_i16 signSize = Vector2_i16.makeZero();
        //Elegir textura del warning
        try {
            signTexture = engine.getGraphicsEngine().createTexture(
                    "/image/plap-plap-plap-plap-get-gluten-get-gluten-get-gluten.png");
            signSize = engine.getGraphicsEngine().getTextureSize(signTexture);
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }

        // timestamp = negativo para que no aparezca nada mas crearlo
        laser = LaserRay.createLaserRay(
                -100,
                LASER_WARNING, LASER_ACTIVE,
                0, LASER_HEIGHT, 200,
                Color4_u8.makeRed()
        );

        // nace aparcado fuera de pantalla por la izquierda
        missile = new Missile(
                -100, MISSILE_WARNING,
                new Vector2_i16(-2000, 0),
                MISSILE_RADIUS, MISSILE_BODY, MISSILE_SPEED,
                new Rect4_i16(new Vector2_i16(0, 0), new Vector2_i16(WARNING_SIZE, WARNING_SIZE)),
                Color4_u8.makeGrey(), Color4_u8.makeRed(), Color4_u8.makeYellow(),
                constants.generalDefaultFontId, FontStyle.CreatePlain(64)
        );

        nextSpawnTime = time.secondsSinceStartF64() + FIRST_DELAY;

        laser.prerender(time);
        missile.prerender(time);

    }

    /**
     * Actualiza los peligros y programa su aparición alternada a intervalos aleatorios.
     *
     * @param time información temporal de la partida
     */
    public void update(TimeInfo time) {
        double now = time.secondsSinceStartF64();

        if (missileActive) {
            missile.update(time);
            // el cuerpo cuelga a la derecha de la cabeza: terminó cuando su extremo sale por la izquierda
            if (missile.getMissilePosition().x + missile.getMissileBody().size.x < 0) {
                missileActive = false;
            }
        }

        boolean laserBusy = now < laser.secondsTimestampFinish();
        if (now >= nextSpawnTime && !laserBusy && !missileActive) {
            if (nextIsLaser) spawnLaser(now);
            else spawnMissile(now);
            nextIsLaser = !nextIsLaser;
            nextSpawnTime = now + MIN_GAP + random.nextDouble() * (MAX_GAP - MIN_GAP);
        }
        laser.prerender(time);
        missile.prerender(time);
    }

    /** Sitúa el siguiente láser en una altura aleatoria y activa su aviso temporal. */
    private void spawnLaser(double now) {
        int y = random.nextInt(GameConstants.RESOLUTION.y - LASER_HEIGHT + 1);
        laser.timestamp = now;
        laser.area.pivot.reset(laser.area.pivot.x, (short) y);
    }

    /** Sitúa el siguiente misil y su aviso junto al borde derecho de la pantalla. */
    private void spawnMissile(double now) {
        int y = MISSILE_RADIUS + random.nextInt(GameConstants.RESOLUTION.y - 2 * MISSILE_RADIUS);

        missile.timestamp = now;
        // la cabeza sale justo fuera de pantalla por la derecha
        missile.getMissilePosition().reset((short) (GameConstants.RESOLUTION.x + MISSILE_RADIUS), (short) y);
        // aviso pegado al borde derecho, a la altura del misil
        missile.getWarningRect().pivot.reset(
                (short) (GameConstants.RESOLUTION.x - WARNING_SIZE - WARNING_MARGIN),
                (short) (y - WARNING_SIZE / 2)
        );
        missile.resetMissileGraphics();
        missile.resetWarningGraphics();
        missileActive = true;
    }

    /**
     * Actualiza la apariencia previa al dibujo del láser y del misil.
     *
     * @param time información temporal de la partida
     * @param engine motor del juego
     */
    public void prerender(TimeInfo time, Engine engine) {
        laser.prerender(time);
        missile.prerender(time);
    }

    /**
     * Indica si el jugador colisiona con el láser activo o con el misil.
     *
     * @param time información temporal para evaluar la fase del láser
     * @param player círculo de colisión del jugador
     * @return {@code true} si un peligro colisiona con el jugador
     */
    public boolean collides(TimeInfo time, Circle3_i16 player) {
        return laser.collides(time, player)
                || (missileActive && missile.collides(player));
    }

    /**
     * Añade a la lista de dibujo las figuras del láser y del misil.
     *
     * @param list lista a la que se añaden las figuras
     * @param <T> tipo de lista que contiene elementos dibujables
     */
    public <T extends List<Drawable>> void appendToDrawList(T list) {
        laser.appendToDrawList(list);
        missile.appendToDrawList(list);
    }
}