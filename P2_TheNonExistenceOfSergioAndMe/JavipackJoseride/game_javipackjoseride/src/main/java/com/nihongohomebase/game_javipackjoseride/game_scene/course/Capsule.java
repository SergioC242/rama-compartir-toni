package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;

public final class Capsule {
    public final Vector2_i16 v0 = Vector2_i16.makeZero();
    public final Vector2_i16 v1 = Vector2_i16.makeZero();
    public short radius;

    /**
     * Crea una cápsula con sus extremos y radio, copiando los valores recibidos.
     *
     * @param v0 primer extremo de la cápsula
     * @param v1 segundo extremo de la cápsula
     * @param radius radio de la cápsula
     */
    public Capsule(Vector2_i16 v0, Vector2_i16 v1, short radius) {
        reset(v0, v1, radius);
    }
    /**
     * Actualiza los extremos y el radio de la cápsula.
     *
     * @param v0 nueva posición del primer extremo
     * @param v1 nueva posición del segundo extremo
     * @param radius nuevo radio de la cápsula
     */
    public void reset(Vector2_i16 v0, Vector2_i16 v1, short radius) {
        this.v0.copyFrom(v0);
        this.v1.copyFrom(v1);
        this.radius = radius;
    }

    // source: https://www.youtube.com/watch?PMltMdi1Wzg
    /** Calcula la distancia con signo entre un punto y la superficie de la cápsula. */
    double distancePoint(Vector2_i16 point) {
        int v1FromV0X = v1.x - v0.x;
        int v1FromV0Y = v1.y - v0.y;

        int pointFromV0X = point.x - v0.x;
        int pointFromV0Y = point.y - v0.y;

        float h = Math.min(
            Math.max(
                (pointFromV0X * v1FromV0X + pointFromV0Y * v1FromV0Y) / (float)(v1FromV0X * v1FromV0X + v1FromV0Y * v1FromV0Y),
                0.0f
            ),
            1.0f
        );

        float displacementX = pointFromV0X - v1FromV0X * h;
        float displacementY = pointFromV0Y - v1FromV0Y * h;
        return (Math.sqrt(displacementX * displacementX + displacementY * displacementY) - radius);
    }
    /** Calcula la distancia con signo entre la cápsula y un círculo. */
    double distanceCircle(Circle3_i16 circle) {
        return distancePoint(circle.centre) - circle.radius;
    }
}
