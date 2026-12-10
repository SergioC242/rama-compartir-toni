package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted;

import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartLaserRayDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartMissileDescriptor;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartZapperDescriptor;

public class CoursePartDescriptor {
    public double metersTimestamp = Double.MAX_VALUE;
    CoursePartType type = CoursePartType.None;

    short coinSpawnCentreY = Short.MAX_VALUE;
    CoursePartZapperDescriptor zapper = null;
    CoursePartMissileDescriptor missile = null;
    CoursePartLaserRayDescriptor laser = null;

    /**
     * Crea un evento del curso que genera una moneda a la altura y distancia indicadas.
     *
     * @param coinSpawnCentreY coordenada vertical del centro de la moneda
     * @param metersTimestamp distancia recorrida a la que se genera la moneda
     * @return descriptor del evento de moneda
     */
    public static CoursePartDescriptor fromCoin(short coinSpawnCentreY, double metersTimestamp) {
        CoursePartDescriptor descriptor = new CoursePartDescriptor();
        descriptor.coinSpawnCentreY = coinSpawnCentreY;
        descriptor.metersTimestamp = metersTimestamp;
        descriptor.type = CoursePartType.Coin;
        return descriptor;
    }
    /**
     * Crea un evento del curso que genera un zapper con el descriptor indicado.
     *
     * @param zapper configuración del zapper
     * @param metersTimestamp distancia recorrida a la que se genera el zapper
     * @return descriptor del evento de zapper
     */
    public static CoursePartDescriptor fromZapper(CoursePartZapperDescriptor zapper, double metersTimestamp) {
        CoursePartDescriptor descriptor = new CoursePartDescriptor();
        descriptor.zapper = zapper;
        descriptor.metersTimestamp = metersTimestamp;
        descriptor.type = CoursePartType.Zapper;
        return descriptor;
    }
    /**
     * Crea un evento del curso que genera un láser con el descriptor indicado.
     *
     * @param laser configuración del láser
     * @param metersTimestamp distancia recorrida a la que se genera el láser
     * @return descriptor del evento de láser
     */
    public static CoursePartDescriptor fromLaser(CoursePartLaserRayDescriptor laser, double metersTimestamp) {
        CoursePartDescriptor descriptor = new CoursePartDescriptor();
        descriptor.laser = laser;
        descriptor.metersTimestamp = metersTimestamp;
        descriptor.type = CoursePartType.Laser;
        return descriptor;
    }
    /**
     * Crea un evento del curso que genera un misil con el descriptor indicado.
     *
     * @param missile configuración del misil
     * @param metersTimestamp distancia recorrida a la que se genera el misil
     * @return descriptor del evento de misil
     */
    public static CoursePartDescriptor fromMissile(CoursePartMissileDescriptor missile, double metersTimestamp) {
        CoursePartDescriptor descriptor = new CoursePartDescriptor();
        descriptor.missile = missile;
        descriptor.metersTimestamp = metersTimestamp;
        descriptor.type = CoursePartType.Missile;
        return descriptor;
    }

    /** Devuelve el tipo de elemento que representa este evento del curso. */
    public CoursePartType getType() { return type; }

    /** Devuelve la coordenada vertical de la moneda; requiere que el tipo sea {@code Coin}. */
    public short getCoinSpawnCentreY() {
        assert getType() == CoursePartType.Coin : "Invalid access to CoursePartDescriptor. Check type == .Coin with .getType()";
        return coinSpawnCentreY;
    }
    /** Devuelve la configuración del zapper; requiere que el tipo sea {@code Zapper}. */
    public CoursePartZapperDescriptor getZapper() {
        assert getType() == CoursePartType.Zapper : "Invalid access to CoursePartDescriptor. Check type == .Zapper with .getType()";
        return zapper;
    }
    /** Devuelve la configuración del misil; requiere que el tipo sea {@code Missile}. */
    public CoursePartMissileDescriptor getMissile() {
        assert getType() == CoursePartType.Missile : "Invalid access to CoursePartDescriptor. Check type == .Missile with .getType()";
        return missile;
    }
    /** Devuelve la configuración del láser; requiere que el tipo sea {@code Laser}. */
    public CoursePartLaserRayDescriptor getLaser() {
        assert getType() == CoursePartType.Laser : "Invalid access to CoursePartDescriptor. Check type == .Laser with .getType()";
        return laser;
    }
}
