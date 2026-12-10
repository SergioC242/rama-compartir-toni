package com.nihongohomebase.engine.api.shape;

import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.data.CopyAssignable;

public class Rect4_i16 implements CopyAssignable<Rect4_i16> {
    public Vector2_i16 pivot;
    public Vector2_i16 size;

    /**
     * Crea un rectángulo a partir de su esquina superior izquierda y sus dimensiones.
     *
     * @param pivot esquina superior izquierda
     * @param size ancho y alto del rectángulo
     */
    public Rect4_i16(Vector2_i16 pivot, Vector2_i16 size) {
        this.pivot = pivot;
        this.size = size;
    }
    /** Crea un rectángulo con posición y dimensiones a cero. */
    public static Rect4_i16 makeZero() {
        return new Rect4_i16(Vector2_i16.makeZero(), Vector2_i16.makeZero());
    }

    /**
     * Copia en este rectángulo la posición y las dimensiones de otro.
     *
     * @param other rectángulo del que se copian los valores
     */
    @Override
    public void copyFrom(Rect4_i16 other) {
        pivot.copyFrom(other.pivot);
        size.copyFrom(other.size);
    }
    /**
     * Indica si el punto está dentro del rectángulo.
     *
     * @param point punto que se comprueba
     * @return {@code true} si el punto está dentro de los límites del rectángulo
     */
    public boolean contains(Vector2_i16 point) {
        int right = pivot.x + size.x;
        int bottom = pivot.y + size.y;
        return point.x >= pivot.x && point.y >= pivot.y && point.x < right && point.y < bottom;
    }

    /**
     * Calcula la distancia con signo de un punto al rectángulo mediante su función de distancia.
     *
     * @param point punto cuya distancia se calcula
     * @return distancia positiva fuera del rectángulo, cero en el borde y negativa en el interior
     * @see <a href="https://www.youtube.com/watch?v=62-pRVZuS5c">Referencia del cálculo</a>
     */
    public double distancePoint(Vector2_i16 point) {
        int halfSizeX = size.x / 2;
        int halfSizeY = size.y / 2;
        int centreX = pivot.x + halfSizeX;
        int centreY = pivot.y + halfSizeY;

        int pointFromCentreX = point.x - centreX;
        int pointFromCentreY = point.y - centreY;

        int qX = Math.abs(pointFromCentreX) - halfSizeX;
        int qY = Math.abs(pointFromCentreY) - halfSizeY;

        int maxQX = Math.max(qX, 0);
        int maxQY = Math.max(qY, 0);
        double lengthMaxQ = Math.sqrt(maxQX * maxQX + maxQY * maxQY);
        double maxComponent = Math.min(Math.max(qX, qY), 0.0);

        return lengthMaxQ + maxComponent;
    }
    /**
     * Calcula la distancia con signo entre el rectángulo y un círculo.
     *
     * @param circle círculo cuya distancia al rectángulo se calcula
     * @return distancia positiva si están separados, cero si se tocan y negativa si se solapan
     */
    public double distanceCircle(Circle3_i16 circle) {
        return distancePoint(circle.centre) - circle.radius;
    }
}
