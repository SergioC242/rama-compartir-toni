package com.nihongohomebase.game_javipackjoseride.game_scene.drawable;

import com.nihongohomebase.engine.api.shape.Rect4_i16;

public class Texture {
    public long texture = Long.MAX_VALUE;
    public final Rect4_i16 destination;
    public final Rect4_i16 source;

    /**
     * Asocia una textura con el rectángulo de origen y el destino donde se dibuja.
     *
     * @param texture identificador de la textura
     * @param destination área de destino en pantalla
     * @param source área de origen dentro de la textura
     */
    public Texture(long texture, Rect4_i16 destination, Rect4_i16 source) {
        this.texture = texture;
        this.destination = destination;
        this.source = source;
    }
}
