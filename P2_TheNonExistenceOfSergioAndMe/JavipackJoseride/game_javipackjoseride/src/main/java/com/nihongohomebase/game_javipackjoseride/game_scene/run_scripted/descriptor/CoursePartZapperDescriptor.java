package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor;

import com.nihongohomebase.engine.api.Color4_u8;

public class CoursePartZapperDescriptor {
    public short spawnPositionY;
    public short length;
    public short radius;
    public short velocityX;
    public double startAngle;
    public double angularSpeed;
    public double rotationMidpoint;
    public final Color4_u8 endpointsColor = Color4_u8.makeBlank();
    public final Color4_u8 lineColor = Color4_u8.makeBlank();

    /**
     * Guarda la posición, geometría, movimiento y colores de un zapper del curso.
     *
     * @param spawnPositionY coordenada vertical de aparición
     * @param length longitud del segmento del zapper
     * @param radius radio de los extremos y de la hitbox
     * @param velocityX velocidad horizontal del zapper
     * @param startAngle ángulo inicial en radianes
     * @param angularSpeed velocidad angular en radianes por segundo
     * @param rotationMidpoint proporción del segmento que define el centro de rotación
     * @param endpointsColor color de los extremos
     * @param lineColor color de la línea del zapper
     */
    public CoursePartZapperDescriptor(
        short spawnPositionY,
        short length,
        short radius,
        short velocityX,
        double startAngle,
        double angularSpeed,
        double rotationMidpoint,
        Color4_u8 endpointsColor,
        Color4_u8 lineColor
    ) {
        this.spawnPositionY = spawnPositionY;
        this.length = length;
        this.radius = radius;
        this.velocityX = velocityX;
        this.startAngle = startAngle;
        this.angularSpeed = angularSpeed;
        this.rotationMidpoint = rotationMidpoint;
        this.endpointsColor.copyFrom(endpointsColor);
        this.lineColor.copyFrom(lineColor);
    }
}
