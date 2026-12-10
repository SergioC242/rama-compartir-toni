package com.nihongohomebase.engine.api.shape;

import com.nihongohomebase.engine.api.Vector2_i16;

public class Circle3_i16 {
    public Vector2_i16 centre;
    public short radius;

    /**
     * Crea un círculo con centro y radio de 16 bits.
     *
     * @param centre centro del círculo
     * @param radius radio del círculo
     */
    public Circle3_i16(Vector2_i16 centre, short radius) {
        reset(centre, radius);
    }
    /**
     * Crea un círculo desde un radio entero representable como {@code short}.
     *
     * @param centre centro del círculo
     * @param radius radio del círculo
     */
    public Circle3_i16(Vector2_i16 centre, int radius) {
        assert radius <= (int)Short.MAX_VALUE;
        reset(centre, (short) radius);
    }
    /**
     * Reemplaza el centro y el radio del círculo.
     *
     * @param centre nuevo centro del círculo
     * @param radius nuevo radio del círculo
     */
    public void reset(final Vector2_i16 centre, final short radius) {
        this.centre = centre;
        this.radius = radius;
    }

    /**
     * Calcula la distancia con signo entre un punto y el borde del círculo.
     *
     * @param point punto cuya distancia se calcula
     * @return distancia positiva fuera del círculo, cero en el borde y negativa en el interior
     */
    public double distancePoint(Vector2_i16 point) {
        int pointFromCentreX = point.x - centre.x;
        int pointFromCentreY = point.y - centre.y;

        return Math.sqrt(pointFromCentreX * pointFromCentreX + pointFromCentreY * pointFromCentreY) - radius;
    }
    /**
     * Calcula la distancia con signo entre los bordes de dos círculos.
     *
     * @param circle otro círculo
     * @return distancia positiva si están separados, cero si se tocan y negativa si se solapan
     */
    public double distanceCircle(Circle3_i16 circle) {
        return distancePoint(circle.centre) - circle.radius;
    }
}
