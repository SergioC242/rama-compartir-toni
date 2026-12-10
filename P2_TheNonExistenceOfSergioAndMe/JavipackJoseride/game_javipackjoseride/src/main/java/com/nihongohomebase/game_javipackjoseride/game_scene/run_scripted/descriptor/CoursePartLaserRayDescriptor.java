package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor;

public class CoursePartLaserRayDescriptor {
    public double warningSecondsDuration;
    public double activeSecondsDuration;
    public short spawnPivotY;
    public short raySizeY;

    /**
     * Guarda la duración del aviso, el ataque y la geometría del rayo.
     *
     * @param warningSecondsDuration duración del aviso, en segundos
     * @param activeSecondsDuration duración del ataque, en segundos
     * @param spawnPivotY coordenada vertical del borde superior del rayo
     * @param raySizeY altura del rayo
     */
    public CoursePartLaserRayDescriptor(
            double warningSecondsDuration,
            double activeSecondsDuration,
            short spawnPivotY,
            short raySizeY
    ) {
        this.warningSecondsDuration = warningSecondsDuration;
        this.activeSecondsDuration = activeSecondsDuration;
        this.spawnPivotY = spawnPivotY;
        this.raySizeY = raySizeY;
    }
}
