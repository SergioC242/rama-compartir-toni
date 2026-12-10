package com.nihongohomebase.engine.api;

import com.nihongohomebase.engine.data.CopyAssignable;

public class Vector2_i16 implements CopyAssignable<Vector2_i16> {
    public short x;
    public short y;

    /**
     * Crea un vector con coordenadas de 16 bits.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    public Vector2_i16(final short x, final short y) {
        reset(x, y);
    }
    /**
     * Crea un vector desde coordenadas enteras representables como {@code short}.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    public Vector2_i16(final int x, final int y) {
        assert x <= (int) Short.MAX_VALUE;
        assert y <= (int) Short.MAX_VALUE;
        reset((short)x, (short)y);
    }
    /** Crea un vector con ambas coordenadas a cero. */
    public static Vector2_i16 makeZero() {
        return new Vector2_i16(0, 0);
    }

    /**
     * Establece las coordenadas del vector.
     *
     * @param x nueva coordenada horizontal
     * @param y nueva coordenada vertical
     */
    public void reset(final short x, final short y) {
        this.x = x;
        this.y = y;
    }
    /**
     * Copia en este vector las coordenadas del vector recibido.
     *
     * @param other vector cuyas coordenadas se copian
     */
    @Override
    public void copyFrom(final Vector2_i16 other) {
        reset(other.x, other.y);
    }
    /**
     * Crea una copia independiente del vector recibido.
     *
     * @param other vector cuyas coordenadas se copian
     * @return nueva instancia con las mismas coordenadas
     */
    public static Vector2_i16 createFrom(final Vector2_i16 other) {
        return new Vector2_i16(other.x, other.y);
    }
}
