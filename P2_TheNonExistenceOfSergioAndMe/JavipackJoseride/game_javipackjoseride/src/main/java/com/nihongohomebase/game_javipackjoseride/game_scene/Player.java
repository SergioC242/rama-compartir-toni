package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;

import java.util.List;

public class Player {
    /** Inicializa la posición, la hitbox y las figuras que representan al jugador. */
    public Player() {
        this.posY = 0;
        this.circle = new Circle3_i16(new Vector2_i16(X, 0), HEIGHT / 2);
        this.headDrawable = Drawable.fromCircle(circle,
                DrawingParameters.withFill(Color4_u8.makeGrey()));
        this.tubeDrawable = Drawable.fromLine(
                circle.centre,
                new Vector2_i16(
                        circle.centre.x + (short)(Math.cos((Math.PI * 2) / 2.5) * (HEIGHT / 1.5)),
                        circle.centre.y + (short)(Math.sin((Math.PI * 2) / 2.5) * (HEIGHT / 1.5))
                ),
                DrawingParameters.withBorderAndStroke(Color4_u8.makeRed(), (byte)(HEIGHT / 4))
        );
        this.tubeDisplacementY = tubeDrawable.getLineVertices()[1].y - circle.centre.y;
    }
    /**
     * Actualiza la velocidad y posición vertical del jugador y sincroniza sus figuras.
     *
     * @param dt tiempo transcurrido desde la actualización anterior, en segundos
     */
    public void update(float dt) {
        // se suma aceleracion dependiendo de accion del player
        if(movingUp){ velocity += ACCELERATION * dt;}
        else{ velocity += GRAVITY * dt;}
        //se capea la velocidad
        velocity = Math.max(-VEL_Y_MAX, Math.min(VEL_Y_MAX, velocity));
        //cambio posicion
        // float previousY = posY;
        posY -= velocity* dt;

        //suelo y techo
        posY = Math.max(0+ HEIGHT/2, Math.min(GameConstants.RESOLUTION.y - HEIGHT/2, posY));
        if(posY == 0 || posY == GameConstants.RESOLUTION.y){velocity = 0;}
        // float dy = posY - previousY;

        //reposicionamos cuerpo
        tubeDrawable.getLineVertices()[1].y = (short)(posY + tubeDisplacementY);
        circle.centre.reset((short) X, (short) posY);
    }
    /**
     * Añade a la lista de dibujo las figuras que forman al jugador.
     *
     * @param list lista a la que se añaden las figuras
     * @param <T> tipo de lista que contiene elementos dibujables
     */
    public <T extends List<Drawable>> void appendToDrawList(T list) {
        list.add(headDrawable);
        list.add(tubeDrawable);
    }

    /** Devuelve el círculo usado como hitbox del jugador. */
    public Circle3_i16 getCircle() { return circle; }
    /** Devuelve la figura dibujable de la cabeza del jugador. */
    public Drawable getHeadDrawable() { return headDrawable; }

    /**
     * Activa o desactiva el movimiento ascendente controlado por el jugador.
     *
     * @param movingUp {@code true} para ascender; {@code false} para dejar de ascender
     */
    public void setMoveUp(boolean movingUp) {
        this.movingUp = movingUp;
    }
    static final int X = 200;
    static final float GRAVITY = -1000f;
    static final float ACCELERATION = -GRAVITY * 2.0f;
    static final float VEL_Y_MAX = 300.0f;

    static final int WIDTH = 100;
    static final int HEIGHT = 100;
    float posY;
    float velocity;
    float tubeDisplacementY;
    boolean movingUp;

    final Circle3_i16 circle;
    final Drawable headDrawable;
    final Drawable tubeDrawable;
}
