package com.nihongohomebase.engine.api;

import com.nihongohomebase.engine.data.CopyAssignable;

public class Vector2_f32 implements CopyAssignable<Vector2_f32> {
    public float x;
    public float y;

    /**
     * Crea un vector con las coordenadas indicadas.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    public Vector2_f32(float x, float y) {
        this.x = x;
        this.y = y;
    }
    /** Crea un vector con ambas coordenadas a cero. */
    public static Vector2_f32 makeZero() { return new Vector2_f32(0.0f, 0.0f); }
    /**
     * Establece las coordenadas del vector.
     *
     * @param x nueva coordenada horizontal
     * @param y nueva coordenada vertical
     */
    public void Reset(float x, float y) {
        this.x = x;
        this.y = y;
    }
    /**
     * Copia en este vector las coordenadas del vector recibido.
     *
     * @param other vector cuyas coordenadas se copian
     */
    @Override
    public void copyFrom(Vector2_f32 other) {
        Reset(other.x, other.y);
    }
}
