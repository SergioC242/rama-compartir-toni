package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor;

import com.nihongohomebase.engine.api.Color4_u8;

public class CoursePartMissileDescriptor {
    public final Color4_u8 headColor = Color4_u8.makeBlank();
    public final Color4_u8 bodyColor = Color4_u8.makeBlank();
    public double warningSecondsDuration;
    public short headRadius;
    public short bodyLength;
    public short spawnPositionY;
    public short velocityX;

    /**
     * Guarda colores, tiempos, dimensiones y movimiento del misil de un evento.
     *
     * @param headColor color de la cabeza del misil
     * @param bodyColor color del cuerpo del misil
     * @param warningSecondsDuration duración del aviso, en segundos
     * @param headRadius radio de la cabeza del misil
     * @param bodyLength longitud del cuerpo del misil
     * @param spawnPositionY coordenada vertical inicial del misil
     * @param velocityX velocidad horizontal del misil
     */
    public CoursePartMissileDescriptor(
            final Color4_u8 headColor,
            final Color4_u8 bodyColor,
            double warningSecondsDuration,
            short headRadius,
            short bodyLength,
            short spawnPositionY,
            short velocityX
    ) {
        this.headColor.copyFrom(headColor);
        this.bodyColor.copyFrom(bodyColor);
        this.warningSecondsDuration = warningSecondsDuration;
        this.headRadius = headRadius;
        this.bodyLength = bodyLength;
        this.spawnPositionY = spawnPositionY;
        this.velocityX = velocityX;
    }
}
