package com.nihongohomebase.game_javipackjoseride.game_scene.course;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.Drawable;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted.descriptor.CoursePartMissileDescriptor;

import java.util.List;

public class Missile {
    static double ATTACK_WARN_ALPHA_FREQUENCY = 6.0;

    double timestamp;
    double secondsWarningDuration;
    /** Devuelve el instante en que termina el aviso y el misil empieza a moverse. */
    double secondsTimestampActivation() { return timestamp + secondsWarningDuration; }
    short velocityX;

    final Drawable missileRect;
    final Drawable missileHeadCircle;
    final Drawable warningSignTriangle;
    final Drawable warningSignText;
    /** Devuelve el círculo que representa la cabeza del misil. */
    Circle3_i16 getMissileCircle() {
        return missileHeadCircle.getCircle();
    }
    /** Devuelve el centro de la cabeza, que sirve como posición del misil. */
    public Vector2_i16 getMissilePosition() {
        return getMissileCircle().centre;
    }
    /** Devuelve el rectángulo que representa el cuerpo del misil. */
    Rect4_i16 getMissileBody() {
        return missileRect.getRect();
    }
    /** Devuelve el rectángulo ocupado por el aviso del misil. */
    public Rect4_i16 getWarningRect() {
        return warningSignText.getText().rect;
    }

    /**
     * Construye el misil, su cuerpo, la cabeza y los elementos gráficos del aviso.
     *
     * @param timestamp instante en que comienza el aviso
     * @param secondsWarningDuration duración del aviso, en segundos
     * @param position posición inicial del centro de la cabeza
     * @param radius radio de la cabeza
     * @param bodyLength longitud del cuerpo
     * @param speedX velocidad horizontal del misil
     * @param warningRect área donde se dibuja el aviso
     * @param bodyColor color del cuerpo
     * @param headColor color de la cabeza
     * @param warningColor color de la señal de aviso
     * @param fontId identificador de la fuente usada en el aviso
     * @param style estilo tipográfico del aviso
     */
    public Missile(
            double timestamp,
            double secondsWarningDuration,
            Vector2_i16 position,
            short radius,
            short bodyLength,
            short speedX,
            Rect4_i16 warningRect,
            Color4_u8 bodyColor,
            Color4_u8 headColor,
            Color4_u8 warningColor,
            long fontId,
            FontStyle style
    ) {
        this.timestamp = timestamp;
        this.secondsWarningDuration = secondsWarningDuration;
        this.velocityX = speedX;

        this.missileHeadCircle = Drawable.fromCircle(new Circle3_i16(position, radius), DrawingParameters.withFill(headColor));
        this.missileRect = Drawable.fromRect(new Rect4_i16(
                Vector2_i16.makeZero(),
                new Vector2_i16(bodyLength, radius * 2)
        ), DrawingParameters.withFill(bodyColor));
        resetMissileGraphics();


        Color4_u8 warningTextColor = warningColor.luminance() >= 0.5 ? Color4_u8.makeBlack() : Color4_u8.makeWhite();
        this.warningSignText = Drawable.fromText(
                Text.createFromRect(fontId, warningRect, style, "!"),
                DrawingParameters.withFill(warningTextColor)
        );
        this.warningSignTriangle = Drawable.fromPolygon(new Vector2_i16[]{
                Vector2_i16.makeZero(), Vector2_i16.makeZero(), Vector2_i16.makeZero()
        }, DrawingParameters.withFill(warningColor));
        regenerateWarningGraphics();
    }

    /** Calcula los vértices del triángulo de aviso según el tamaño de su rectángulo. */
    void regenerateWarningGraphics() {
        int warningRadius = getWarningRect().size.x / 2;
        int warningCentreX = getWarningRect().pivot.x + warningRadius;
        int warningCentreY = getWarningRect().pivot.y + warningRadius;
        Vector2_i16[] vertices = warningSignTriangle.getPolygonVertices();
        double theta = -Math.PI * 0.5;
        assert vertices.length == 3;
        double dTheta = Math.PI * 2 / vertices.length;
        for (Vector2_i16 vertex : vertices) {
            vertex.reset(
                    (short) (warningCentreX + Math.cos(theta) * warningRadius),
                    (short) (warningCentreY + Math.sin(theta) * warningRadius)
            );
            theta -= dTheta;
        }
    }
    /** Desplaza el triángulo de aviso para centrarlo en la posición actual del texto. */
    void resetWarningGraphics() {
        int newWarningRadius = getWarningRect().size.x / 2;
        int newWarningCentreX = getWarningRect().pivot.x + newWarningRadius;
        int newWarningCentreY = getWarningRect().pivot.y + newWarningRadius;

        Vector2_i16[] vertices = warningSignTriangle.getPolygonVertices();
        assert vertices.length == 3;
        int centreX = (vertices[0].x + vertices[1].x + vertices[2].x) / 3;
        int centreY = (vertices[0].y + vertices[1].y + vertices[2].y) / 3;

        short displacementX = (short)(newWarningCentreX - centreX);
        short displacementY = (short)(newWarningCentreY - centreY);
        for (Vector2_i16 vertex : vertices) {
            vertex.x += displacementX;
            vertex.y += displacementY;
        }
    }
    /** Alinea el rectángulo del cuerpo con la cabeza del misil. */
    void resetMissileGraphics() {
        var body = getMissileBody();
        body.pivot.reset(getMissilePosition().x, (short)(getMissilePosition().y - getMissileCircle().radius));
    }


    /**
     * Desplaza horizontalmente el misil una vez terminado el tiempo de aviso.
     *
     * @param time información temporal para determinar la activación y el desplazamiento
     */
    public void update(TimeInfo time) {
        double now = time.secondsSinceStartF64();
        if (now >= secondsTimestampActivation()) {
            double dt = time.secondsDeltaTimeF64();
            getMissilePosition().x += (short)(dt * velocityX);
        }
    }

    /**
     * Actualiza la transparencia del aviso o lo oculta al comenzar el ataque.
     *
     * @param time información temporal para determinar la fase del misil
     */
    public void prerender(TimeInfo time) {
        double now = time.secondsSinceStartF64();
        if (now >= secondsTimestampActivation()) {
            warningSignText.drawing.fillColor.a = 0;
            warningSignTriangle.drawing.fillColor.a = 0;
            resetMissileGraphics();
        } else if (now >= timestamp) {
            double phase = now - timestamp;
            double phaseNormalised = phase / secondsWarningDuration;

            double fade = Math.sqrt(1.0 - phaseNormalised);
            double flash = Math.sin(phaseNormalised * Math.PI * 2 * ATTACK_WARN_ALPHA_FREQUENCY) * 0.5 + 0.5;

            byte alpha = (byte)(fade * flash * 255.0);
            warningSignText.drawing.fillColor.a = alpha;
            warningSignTriangle.drawing.fillColor.a = alpha;
            resetWarningGraphics();
        }
    }

    /**
     * Añade a la lista de dibujo la cabeza, el cuerpo y el aviso del misil.
     *
     * @param list lista a la que se añaden las figuras
     * @param <T> tipo de lista que contiene elementos dibujables
     */
    public <T extends List<Drawable>> void appendToDrawList(T list) {
        list.add(missileHeadCircle);
        list.add(missileRect);
        list.add(warningSignTriangle);
        list.add(warningSignText);
    }

    /**
     * Comprueba si un círculo toca la cabeza o el cuerpo del misil.
     *
     * @param other círculo cuya colisión se quiere comprobar
     * @return {@code true} si el círculo toca el misil
     */
    public boolean collides(Circle3_i16 other) {
        return getMissileCircle().distanceCircle(other) <= 0.0
                || getMissileBody().distanceCircle(other) <= 0.0;
    }

    /**
     * Reconfigura la posición, velocidad, dimensiones y colores del misil reutilizado.
     *
     * @param timestamp instante en que comienza el aviso
     * @param descriptor configuración del misil
     * @param positionX coordenada horizontal de referencia del misil
     * @param warningOffsetX desplazamiento horizontal del aviso respecto al misil
     */
    public void reset(double timestamp, CoursePartMissileDescriptor descriptor, short positionX, short warningOffsetX) {
        this.timestamp = timestamp;
        this.secondsWarningDuration = descriptor.warningSecondsDuration;
        this.velocityX = descriptor.velocityX;

        var position = this.getMissilePosition();
        position.reset((short)(positionX + descriptor.bodyLength + descriptor.headRadius), descriptor.spawnPositionY);

        getMissileCircle().radius = descriptor.headRadius;
        getMissileBody().size.x = descriptor.bodyLength;
        missileHeadCircle.drawing.fillColor.copyFrom(descriptor.headColor);
        missileRect.drawing.fillColor.copyFrom(descriptor.bodyColor);

        getWarningRect().pivot.reset(
                (short)(positionX - descriptor.headRadius - descriptor.bodyLength + warningOffsetX),
                (short)(descriptor.spawnPositionY - descriptor.headRadius)
        );

        resetMissileGraphics();
        resetWarningGraphics();
    }
}
