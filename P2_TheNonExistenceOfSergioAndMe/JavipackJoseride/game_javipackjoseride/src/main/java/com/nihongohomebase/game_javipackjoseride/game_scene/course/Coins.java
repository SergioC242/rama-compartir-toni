package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.Drawable;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameConstants;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRun;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameSceneRunInfinite;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;

import java.util.List;
import java.util.Random;

public class Coins {
    static final int MAX_COINS = 30;
    static final int RADIUS = 40;
    static final int STEP_Y = 2 * RADIUS;
    static final int SPACING_X = 2 * RADIUS + 10;
    static final int MIN_GROUP = 3;
    static final int MAX_GROUP = 6;
    static final float KEEP_DIR_CHANCE = 0.7f;
    static final int SLOPE_STEP = RADIUS;
    static final int GROUP_GAP_MIN = 300;
    static final int GROUP_GAP_MAX = 900;

    int currentGap = GROUP_GAP_MIN;

    Coin lastCoin = null;

    public static class Coin {
        float posX, posY;
        boolean active = false;
        final Circle3_i16 circle;
        final Drawable drawable;

        /** Crea una moneda fuera de pantalla con su círculo de colisión y figura gráfica. */
        public Coin() {
            circle = new Circle3_i16(new Vector2_i16(GameConstants.RESOLUTION.x + RADIUS, 0), RADIUS);
            drawable = Drawable.fromCircle(circle,
                    DrawingParameters.withFill(Color4_u8.fromComponents(0xf3, 0xa5, 0x0e, 0xFF)));
        }
        // public Drawable getDrawable() { return drawable; }

        /** Indica si la moneda participa actualmente en el juego. */
        public boolean isActive() {
            return active;
        }
        /**
         * Activa la moneda en la posición indicada y sincroniza su hitbox.
         *
         * @param x coordenada horizontal de la moneda
         * @param y coordenada vertical de la moneda
         */
        public void activate(float x, float y) {
            active = true;
            posX = x;
            posY = y;
            sync();
        }

        /** Desactiva la moneda y la devuelve a una posición fuera de pantalla. */
        public void deactivate() {
            active = false;
            posX = GameConstants.RESOLUTION.x + RADIUS;
            sync();
        }

        /**
         * Desplaza la moneda según el tiempo y la velocidad del nivel.
         *
         * @param dt tiempo desde la actualización anterior, en segundos
         * @param speed velocidad horizontal del nivel
         */
        public void update(float dt, float speed) {
            posX -= (short)(speed * dt);
            // System.out.println("Speed coins: "+speed);
            if (posX < -RADIUS) deactivate();
            else sync();
        }

        /** Devuelve el radio usado por la hitbox de la moneda. */
        public short getRadius() {
            return circle.radius;
        }

        /** Actualiza el centro del círculo para que coincida con la posición de la moneda. */
        void sync() {
            circle.centre.reset((short) posX, (short) posY);
        }
        /**
         * Añade la figura de la moneda a la lista de dibujo.
         *
         * @param list lista a la que se añade la figura
         * @param <T> tipo de lista que contiene elementos dibujables
         */
        public <T extends List<Drawable>> void appendToDrawList(T list) {
            list.add(drawable);
        }
        /**
         * Indica si la hitbox de la moneda se solapa con el círculo del jugador.
         *
         * @param player círculo de colisión del jugador
         * @return {@code true} si las hitboxes se solapan
         */
        public boolean collides(Circle3_i16 player) {
            return circle.distanceCircle(player) <= 0.0;
        }
    }

    final GameSceneRun game;
    final Coin[] coins = new Coin[MAX_COINS];
    final Random random = new Random();

    /**
     * Crea el grupo de monedas reutilizables asociado a una escena de juego.
     *
     * @param game escena que proporciona la velocidad actual del nivel
     */
    public Coins(GameSceneRun game) {
        this.game = game;
        for (int i = 0; i < MAX_COINS; i++) coins[i] = new Coin();
    }

    /**
     * Mueve las monedas activas y crea un grupo nuevo cuando corresponde.
     *
     * @param dt tiempo desde la actualización anterior, en segundos
     */
    public void update(float dt) {
        float speed = game.getLevelSpeed();
        for (Coin coin : coins) {
            if (coin.active) coin.update(dt, speed);
        }
        if (groupFullyOnScreen()) spawnGroup();
    }

    /** Indica si el último grupo ha avanzado lo suficiente para generar el siguiente. */
    private boolean groupFullyOnScreen() {
        return lastCoin == null
                || !lastCoin.active
                || lastCoin.posX + RADIUS + currentGap <= GameConstants.RESOLUTION.x;
    }

    /** Genera un grupo de monedas con tamaño, altura y pendiente aleatorios. */
    private void spawnGroup() {
        int n = MIN_GROUP + random.nextInt(MAX_GROUP - MIN_GROUP + 1);
        if (freeCount() < n) return;

        int slope = (random.nextInt(3) - 1) * SLOPE_STEP;

        float maxDev = SLOPE_STEP * (n - 1);
        float lo = RADIUS + maxDev;
        float hi = GameConstants.RESOLUTION.y - RADIUS - maxDev;
        float y = lo + random.nextFloat() * (hi - lo);

        float startX = GameConstants.RESOLUTION.x + RADIUS;
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                if (random.nextInt(4) == 0) {//decide si cambiar la pendiente
                    if (slope == 0) {
                        int s = 1 + random.nextInt(SLOPE_STEP);
                        slope = random.nextBoolean() ? s : -s;
                    } else {
                        slope = random.nextBoolean() ? -slope : 0;
                    }
                }
                y += slope;
            }
            Coin coin = freeCoin();
            coin.activate(startX + i * SPACING_X, y);
            lastCoin = coin;
        }
        currentGap = GROUP_GAP_MIN + random.nextInt(GROUP_GAP_MAX - GROUP_GAP_MIN + 1);
    }

    /** Elige aleatoriamente si se mantiene la dirección vertical o se cambia. */
    private int nextDir(int dir) {
        if (random.nextFloat() < KEEP_DIR_CHANCE) return dir;
        int d;
        do { d = random.nextInt(3) - 1; } while (d == dir);
        return d;
    }

    /** Cuenta cuántas monedas del grupo están disponibles para reutilizar. */
    private int freeCount() {
        int c = 0;
        for (Coin coin : coins) if (!coin.active) c++;
        return c;
    }

    /** Devuelve la primera moneda inactiva disponible, o {@code null} si no hay. */
    private Coin freeCoin() {
        for (Coin coin : coins) if (!coin.active) return coin;
        return null;
    }

    /**
     * Desactiva las monedas tocadas por el jugador y devuelve cuántas recogió.
     *
     * @param player círculo de colisión del jugador
     * @return número de monedas recogidas durante esta llamada
     */
    public int collect(Circle3_i16 player) {
        int collected = 0;
        for (Coin coin : coins) {
            if (coin.active && coin.circle.distanceCircle(player) <= 0.0) {
                coin.deactivate();
                collected++;
            }
        }
        return collected;
    }

    /**
     * Devuelve la figura gráfica de la moneda situada en el índice indicado.
     *
     * @param i índice de la moneda en el grupo
     * @return figura dibujable de la moneda
     */
    public Drawable getDrawable(int i) { return coins[i].drawable; }
    /** Devuelve el número de monedas reservadas en este grupo. */
    public int count() { return MAX_COINS; }
}