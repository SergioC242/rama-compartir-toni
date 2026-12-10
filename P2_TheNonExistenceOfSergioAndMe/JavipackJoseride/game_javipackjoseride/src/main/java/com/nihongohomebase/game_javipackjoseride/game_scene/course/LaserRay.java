package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.Game;
import com.nihongohomebase.game_javipackjoseride.game_scene.Drawable;
import com.nihongohomebase.game_javipackjoseride.game_scene.GameConstants;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartLaserRayDescriptor;

import java.io.FileNotFoundException;
import java.util.List;

// TODO: change warning to tri
public class LaserRay {
    static double ATTACK_WARN_ALPHA_FREQUENCY = 6.0;
    double timestamp;
    double secondsWarningDuration;
    double secondsActiveDuration;
    /** Devuelve el instante en que termina el aviso y comienza el ataque. */
    double secondsTimestampActivation() { return timestamp + secondsWarningDuration; }
    /** Devuelve el instante en que finaliza la fase activa del láser. */
    double secondsTimestampFinish() { return secondsTimestampActivation() + secondsActiveDuration; }
    /**
     * Indica si el láser sigue dentro de su periodo de aviso o ataque.
     *
     * @param nowTimestamp instante actual, en segundos
     * @return {@code true} mientras el aviso o el ataque sigan activos
     */
    public boolean isActive(double nowTimestamp) {
        return nowTimestamp <= secondsTimestampFinish();
    }

    final Rect4_i16 area;
    final Drawable attackRect;
    final Drawable warningTriangleLeft;
    final Drawable warningTriangleRight;
    /** Devuelve la figura gráfica del área de ataque del láser. */
    public Drawable getAttackRect() { return attackRect; }


    /**
     * Construye el láser y sus figuras de ataque y aviso.
     *
     * @param timestamp instante en que comienza el aviso
     * @param secondsWarningDuration duración del aviso, en segundos
     * @param secondsActiveDuration duración del ataque, en segundos
     * @param area rectángulo que delimita el área del rayo
     * @param warningTriangleRadius radio del triángulo la señal de aviso
     * @param warningBaseColor color base del rayo
     */
    public LaserRay(
            double timestamp,
            double secondsWarningDuration,
            double secondsActiveDuration,
            Rect4_i16 area,
            short warningTriangleRadius,
            Color4_u8 warningBaseColor
    ) {
        this.timestamp = timestamp;
        this.secondsWarningDuration = secondsWarningDuration;
        this.secondsActiveDuration = secondsActiveDuration;
        this.area = area;
        this.attackRect = Drawable.fromRect(area, DrawingParameters.withFill(Color4_u8.createFrom(warningBaseColor)));

        this.warningTriangleLeft = Drawable.fromPolygon(
                new Vector2_i16[]{ Vector2_i16.makeZero(), Vector2_i16.makeZero(), Vector2_i16.makeZero()},
                DrawingParameters.withFill(warningBaseColor)
        );
        this.warningTriangleRight = Drawable.fromPolygon(
                new Vector2_i16[]{ Vector2_i16.makeZero(), Vector2_i16.makeZero(), Vector2_i16.makeZero()},
                DrawingParameters.withFill(warningBaseColor)
        );
        regenerateWarningTriangles(warningTriangleRadius);
        resetWarningTriangles();
    }

    /**
     * Crea un láser de ancho completo y construye su textura de aviso.
     *
     * @param timestamp instante en que comienza el aviso
     * @param secondsWarningDuration duración del aviso, en segundos
     * @param secondsActiveDuration duración del ataque, en segundos
     * @param pivotY coordenada vertical del borde superior del rayo
     * @param sizeY altura del rayo
     * @param warningBaseColor color base del rayo
     * @return láser configurado con el aviso y el área de ataque indicados
     */
    public static LaserRay createLaserRay(
            double timestamp,
            double secondsWarningDuration,
            double secondsActiveDuration,
            int pivotY,
            int sizeY,
            int warningTriangleRadius,
            Color4_u8 warningBaseColor
    ) {
        return new LaserRay(
                timestamp,
                secondsWarningDuration,
                secondsActiveDuration,
                new Rect4_i16(
                        new Vector2_i16(0, pivotY),
                        new Vector2_i16(GameConstants.RESOLUTION.x, sizeY)
                ),
                (short)warningTriangleRadius,
                warningBaseColor
        );
    }

    /** Coloca y ajusta la textura de aviso respecto al área del láser. */
    void resetWarningTriangles() {
        var verticesLeft = warningTriangleLeft.getPolygonVertices();
        var verticesRight = warningTriangleRight.getPolygonVertices();
        assert verticesLeft.length == 3;
        assert verticesRight.length == 3;

        double leftCentreX = (verticesLeft[0].x + verticesLeft[1].x + verticesLeft[2].x) / 3.0;
        double leftCentreY = (verticesLeft[0].y + verticesLeft[1].y + verticesLeft[2].y) / 3.0;

        double rightCentreX = (verticesRight[0].x + verticesRight[1].x + verticesRight[2].x) / 3.0;
        double rightCentreY = (verticesRight[0].y + verticesRight[1].y + verticesRight[2].y) / 3.0;

        double v0FromCentreLeftX = verticesLeft[0].x - leftCentreX;
        double v0FromCentreLeftY = verticesLeft[0].y - leftCentreY;
        double radius = Math.sqrt(v0FromCentreLeftX * v0FromCentreLeftX + v0FromCentreLeftY * v0FromCentreLeftY);
        double apothem = radius * 0.5;

        double leftTargetCentreX = area.pivot.x + apothem;
        double leftTargetCentreY = area.pivot.y + area.size.y * 0.5;
        double rightTargetCentreX = area.pivot.x + area.size.x - apothem;
        double rightTargetCentreY = area.pivot.y + area.size.y * 0.5;
        for (var v : verticesLeft) {
            v.x += (short)(leftTargetCentreX - leftCentreX);
            v.y += (short)(leftTargetCentreY - leftCentreY);
        }
        for (var v : verticesRight) {
            v.x += (short)(rightTargetCentreX - rightCentreX);
            v.y += (short)(rightTargetCentreY - rightCentreY);
        }
    }

    void regenerateWarningTriangles(short radius) {
        var verticesLeft = warningTriangleLeft.getPolygonVertices();
        var verticesRight = warningTriangleRight.getPolygonVertices();
        assert verticesLeft.length == 3;
        assert verticesRight.length == 3;

        double theta = -Math.PI;
        double dTheta = -(Math.PI * 2.0) / 3.0;
        for (int i = 0; i < 3; ++i) {
            double cos = Math.cos(theta);
            double sin = Math.sin(theta);
            verticesLeft[i].x = (short)(-cos * radius);
            verticesLeft[i].y = (short)(sin * radius);

            verticesRight[i].x = (short)(cos * radius);
            verticesRight[i].y = (short)(sin * radius);

            theta += dTheta;
        }
    }


    /**
     * Ajusta la transparencia de aviso y ataque según la fase temporal actual.
     *
     * @param time información temporal para determinar la fase del láser
     */
    public void prerender(TimeInfo time) {
        double now = time.secondsSinceStartF64();
        if (now >= secondsTimestampFinish()) {
            warningTriangleLeft.drawing.fillColor.a = 0;
            warningTriangleRight.drawing.fillColor.a = 0;
            attackRect.drawing.fillColor.a = 0;
        } else if (now >= secondsTimestampActivation()) {
            warningTriangleLeft.drawing.fillColor.a = 0;
            warningTriangleRight.drawing.fillColor.a = 0;
            double phaseTime = now - secondsTimestampActivation();
            double phaseTimeNormalised = phaseTime / secondsActiveDuration;

            double attackAlpha = Math.sqrt(1.0 - phaseTimeNormalised);
            attackRect.drawing.fillColor.a = (byte)(attackAlpha * 255);

//            double attackR = attackAlpha;
//            double attackGB =  0.5 - attackR * 0.5;
//            attackRect.drawing.fillColor.r = (byte)(attackR * 255);
//            attackRect.drawing.fillColor.g = (byte)(attackGB * 255);
//            attackRect.drawing.fillColor.b = (byte)(attackGB * 255);
        } else if (now >= timestamp) {
            double phaseTime = now - timestamp;
            double phaseTimeNormalised = phaseTime / secondsWarningDuration;

            double signAlpha = Math.sqrt(1.0 - phaseTimeNormalised);
            double attackAplha = Math.sin(phaseTimeNormalised * Math.PI * 2 * ATTACK_WARN_ALPHA_FREQUENCY) * 0.5 + 0.5;

            warningTriangleLeft.drawing.fillColor.a = (byte)(signAlpha * 255);
            warningTriangleRight.drawing.fillColor.a = (byte)(signAlpha * 255);
            attackRect.drawing.fillColor.a = (byte)(attackAplha * 255);
        }
        resetWarningTriangles();
    }

    /**
     * Añade a la lista de dibujo el rayo y la señal de aviso.
     *
     * @param list lista a la que se añaden las figuras
     * @param <T> tipo de lista que contiene elementos dibujables
     */
    public <T extends List<Drawable>> void appendToDrawList(T list) {
        list.add(attackRect);
        list.add(warningTriangleLeft);
        list.add(warningTriangleRight);
    }

    /**
     * Comprueba si el jugador toca el área del rayo durante su fase de ataque.
     *
     * @param time información temporal para determinar si el ataque está activo
     * @param player círculo de colisión del jugador
     * @return {@code true} si el rayo activo colisiona con el jugador
     */
    public boolean collides(TimeInfo time, Circle3_i16 player) {
        double now = time.secondsSinceStartF64();
        return now >= secondsTimestampActivation() && now < secondsTimestampFinish()
                && area.distanceCircle(player) <= 0.0f;
    }

    /**
     * Reinicia la duración, posición y tamaño del láser usando un descriptor.
     *
     * @param timestamp instante en que comienza el aviso
     * @param descriptor configuración del rayo y de sus fases
     */
    public void reset(double timestamp, CoursePartLaserRayDescriptor descriptor) {
        this.timestamp = timestamp;
        this.secondsWarningDuration = descriptor.warningSecondsDuration;
        this.secondsActiveDuration = descriptor.activeSecondsDuration;

        this.area.pivot.y = descriptor.spawnPivotY;
        this.area.size.y = descriptor.raySizeY;
    }
}
